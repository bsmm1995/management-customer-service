import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { Configuration } from '../api/configuration';
import { routes } from './app.routes';
import { AuthPage } from './auth-page';
import { SessionStore } from './session';
import { WelcomePage } from './welcome-page';

describe('identity flow', () => {
  let http: HttpTestingController;
  let harness: RouterTestingHarness;
  let session: SessionStore;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter(routes),
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: Configuration,
          useFactory: (store: SessionStore) =>
            new Configuration({
              basePath: '',
              credentials: { bearer: () => store.token || undefined },
            }),
          deps: [SessionStore],
        },
      ],
    });
    http = TestBed.inject(HttpTestingController);
    session = TestBed.inject(SessionStore);
    harness = await RouterTestingHarness.create();
  });

  afterEach(() => http.verify());

  it('blocks protected routes and invalid logins', async () => {
    await harness.navigateByUrl('/welcome');
    expect(TestBed.inject(Router).url).toBe('/login');
    const page = await harness.navigateByUrl('/login', AuthPage);
    page.submit();
    expect(page.login.invalid).toBe(true);
    http.expectNone('/api/v1/auth/login');
  });

  it('loads the authorized menu with bearer credentials', async () => {
    const page = await harness.navigateByUrl('/login', AuthPage);
    page.login.setValue({ username: 'operator1', password: 'Password1' });
    page.submit();
    expect(page.loading).toBe(true);
    http.expectOne('/api/v1/auth/login').flush({ data: { token: 'token' } });
    const profile = http.expectOne('/api/v1/profile');
    const menu = http.expectOne((req) => req.url === '/api/v1/menu');
    expect(profile.request.headers.get('Authorization')).toBe('Bearer token');
    expect(menu.request.headers.get('Authorization')).toBe('Bearer token');
    profile.flush({ data: { id: 1, username: 'operator1', role: 'ADMIN' } });
    menu.flush({ data: [{ path: 'users' }] });
    await harness.navigateByUrl('/section/tickets');
    expect(TestBed.inject(Router).url).toBe('/welcome');
    http
      .expectOne('/api/v1/profile')
      .flush({ data: { id: 1, username: 'operator1', role: 'ADMIN', attended: 5 } });
    expect(session.profile()?.attended).toBe(5);
    await harness.navigateByUrl('/section/users');
    expect(TestBed.inject(Router).url).toBe('/section/users');
    http
      .expectOne((r) => r.url === '/api/v1/users')
      .flush({ data: [], meta: { pagination: { totalElements: 0 } } });
  });

  it('clears session on login error', async () => {
    const page = await harness.navigateByUrl('/login', AuthPage);
    page.login.setValue({ username: 'operator1', password: 'incorrecta' });
    page.submit();
    http.expectOne('/api/v1/auth/login').flush({}, { status: 401, statusText: 'Unauthorized' });
    expect(page.error).toContain('incorrectos');
    expect(page.loading).toBe(false);
    expect(session.token).toBe('');
  });

  it('requests recovery without disclosing membership', async () => {
    const page = await harness.navigateByUrl('/forgot', AuthPage);
    page.forgot.setValue({ email: 'test@example.com' });
    page.submit();
    http.expectOne('/api/v1/auth/forgot').flush(null, { status: 204, statusText: 'No Content' });
    expect(page.success).toContain('Si existe');
  });

  it('checks confirmation and consumes the fragment token', async () => {
    window.history.replaceState({}, '', '/reset#' + 'a'.repeat(64));
    const page = await harness.navigateByUrl('/reset#' + 'a'.repeat(64), AuthPage);
    page.reset.setValue({ password: 'Password1', confirm: 'distinta' });
    page.submit();
    http.expectNone('/api/v1/auth/reset');
    page.reset.setValue({ password: 'Password1', confirm: 'Password1' });
    page.submit();
    const request = http.expectOne('/api/v1/auth/reset');
    expect(request.request.body).toEqual({ token: 'a'.repeat(64), password: 'Password1' });
    request.flush(null, { status: 204, statusText: 'No Content' });
    expect(page.success).toContain('actualizada');
  });

  it('reports recovery errors', async () => {
    const page = await harness.navigateByUrl('/forgot', AuthPage);
    page.forgot.setValue({ email: 'test@example.com' });
    page.submit();
    http.expectOne('/api/v1/auth/forgot').flush({}, { status: 500, statusText: 'Error' });
    expect(page.error).toContain('No fue posible');
    expect(page.loading).toBe(false);
  });

  it('revokes the session and protects navigation', async () => {
    session.token = 'token';
    session.profile.set({
      id: 1,
      username: 'operator1',
      email: 'a@example.com',
      role: 'ADMIN',
      attended: 0,
      pending: 0,
      waiting: 0,
      inProgress: 0,
      completed: 0,
    });
    const page = await harness.navigateByUrl('/welcome', WelcomePage);
    http.expectOne('/api/v1/profile').flush({ data: session.profile() });
    page.logout();
    const request = http.expectOne('/api/v1/auth/logout');
    expect(request.request.headers.get('Authorization')).toBe('Bearer token');
    request.flush(null, { status: 204, statusText: 'No Content' });
    expect(session.token).toBe('');
    await harness.fixture.whenStable();
    expect(TestBed.inject(Router).url).toBe('/login');
    await harness.navigateByUrl('/welcome');
    expect(TestBed.inject(Router).url).toBe('/login');
  });
});
