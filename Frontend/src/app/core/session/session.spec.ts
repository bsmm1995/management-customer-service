import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { ProfileService } from '@api/api/profile.service';
import { provideApi } from '@core/http/provide-api';
import { Profile } from '@api/model/profile';
import { routes } from '../../app.routes';
import { sessionInterceptor } from './session.interceptor';
import { SessionService } from './session.service';
import { SessionStore } from './session.store';

const TOKEN = 'token';
const admin: Profile = {
  id: 'account-1',
  username: 'operator1',
  email: 'operator1@example.org',
  role: 'ADMIN',
  attended: 0,
  pending: 0,
  waiting: 0,
  inProgress: 0,
  completed: 0,
};

describe('session', () => {
  let http: HttpTestingController;
  let harness: RouterTestingHarness;
  let session: SessionStore;
  const url = () => TestBed.inject(Router).url;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter(routes, withComponentInputBinding()),
        provideHttpClient(withInterceptors([sessionInterceptor])),
        provideHttpClientTesting(),
        provideApi(),
      ],
    });
    http = TestBed.inject(HttpTestingController);
    session = TestBed.inject(SessionStore);
    harness = await RouterTestingHarness.create();
  });

  afterEach(() => http.verify());

  function open(menu: string[]) {
    session.authorize(TOKEN);
    session.menu.set(menu);
    session.profile.set(admin);
  }

  /** The router reaches the guard after loading the layout, so the request is not immediate. */
  const request = (address: string) => vi.waitFor(() => http.expectOne((r) => r.url === address));

  it.each(['/', '/payments', '/unknown'])(
    'sends people without a session from %s to the login page',
    async (address) => {
      const navigation = harness.navigateByUrl(address);
      (await request('/api/v1/auth/refresh')).flush(
        {},
        { status: 401, statusText: 'Unauthorized' },
      );
      await navigation;
      expect(url()).toBe('/login');
      expect(session.token()).toBe('');
    },
  );

  it('stays on the same section after a reload', async () => {
    const navigation = harness.navigateByUrl('/cashiers');
    (await request('/api/v1/auth/refresh')).flush({ data: { token: TOKEN } });
    http.expectOne('/api/v1/profile').flush({ data: admin });
    http.expectOne((r) => r.url === '/api/v1/menu').flush({ data: [{ path: 'cashiers' }] });
    await navigation;
    expect(url()).toBe('/cashiers');
    (await request('/api/v1/cashiers')).flush({
      data: [],
      meta: { pagination: { totalElements: 0 } },
    });
  });

  it('loads the profile and the menu with the new token', () => {
    TestBed.inject(SessionService)
      .signIn({ username: admin.username, password: 'Password1' })
      .subscribe();
    http.expectOne('/api/v1/auth/login').flush({ data: { token: TOKEN } });
    const profile = http.expectOne('/api/v1/profile');
    expect(profile.request.headers.get('Authorization')).toBe(`Bearer ${TOKEN}`);
    profile.flush({ data: admin });
    http.expectOne((r) => r.url === '/api/v1/menu').flush({ data: [{ path: 'payments' }] });
    expect(session.active()).toBe(true);
    expect(session.menu()).toEqual(['payments']);
  });

  it('sends the token only to the API', () => {
    open([]);
    TestBed.inject(HttpClient).get('https://example.org/file').subscribe();
    const request = http.expectOne('https://example.org/file').request;
    expect(request.headers.has('Authorization')).toBe(false);
  });

  it('keeps nothing when the credentials are rejected', () => {
    let status = 0;
    TestBed.inject(SessionService)
      .signIn({ username: admin.username, password: 'wrong' })
      .subscribe({ error: (failure) => (status = failure.status) });
    http.expectOne('/api/v1/auth/login').flush({}, { status: 401, statusText: 'Unauthorized' });
    expect(status).toBe(401);
    expect(session.token()).toBe('');
  });

  it('opens only the sections of the menu', async () => {
    open(['cashiers']);
    await harness.navigateByUrl('/payments');
    expect(url()).toBe('/home');
    http.expectOne('/api/v1/profile').flush({ data: admin });
    http
      .expectOne((r) => r.url === '/api/v1/users')
      .flush({ data: [], meta: { pagination: { totalElements: 0 } } });
    await harness.navigateByUrl('/cashiers');
    expect(url()).toBe('/cashiers');
    http
      .expectOne((r) => r.url === '/api/v1/cashiers')
      .flush({ data: [], meta: { pagination: { totalElements: 0 } } });
  });

  it('returns to the login page when the server ends the session', async () => {
    open([]);
    TestBed.inject(ProfileService)
      .getProfile()
      .subscribe({ error: () => undefined });
    http.expectOne('/api/v1/profile').flush({}, { status: 401, statusText: 'Unauthorized' });
    await harness.fixture.whenStable();
    expect(session.active()).toBe(false);
    expect(url()).toBe('/login?expired=true');
  });

  it('ends the session when the server already forgot it', () => {
    open([]);
    TestBed.inject(SessionService).signOut().subscribe();
    http.expectOne('/api/v1/auth/logout').flush({}, { status: 401, statusText: 'Unauthorized' });
    expect(session.token()).toBe('');
  });
});
