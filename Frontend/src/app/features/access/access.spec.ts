import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideApi } from '@core/http/provide-api';
import { provideRouter } from '@angular/router';
import { ForgotPasswordPage } from './pages/forgot-password.page';
import { RegistrationPage } from './pages/registration.page';
import { ResetPasswordPage } from './pages/reset-password.page';

const person = { firstName: 'María José', lastName: 'Díaz', identification: '0912345678' };
const contact = {
  email: 'maria@example.org',
  phone: '0991234567',
  address: 'Avenida Central 124, Quito',
  addressReference: 'Frente al parque central',
};
const access = { username: 'maria2026', password: 'Password1' };

describe('access pages', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting(), provideApi()],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  async function render<T>(page: new () => T) {
    const fixture = TestBed.createComponent(page);
    await fixture.whenStable();
    return fixture;
  }

  it('advances only when the current step is valid', async () => {
    const fixture = await render(RegistrationPage);
    const page = fixture.componentInstance;
    page.next();
    expect(page.step()).toBe(0);
    page.form.patchValue(person);
    page.next();
    expect(page.step()).toBe(1);
    await fixture.whenStable();
    const labels = [...fixture.nativeElement.querySelectorAll('label')].map((l) => l.textContent);
    expect(labels).toEqual(['Correo electrónico', 'Teléfono celular', 'Dirección', 'Referencia']);
  });

  it('sends the whole registration from the last step', async () => {
    const page = (await render(RegistrationPage)).componentInstance;
    page.form.setValue({ ...person, ...contact, ...access });
    page.next();
    page.next();
    page.next();
    const request = http.expectOne('/api/v1/registration');
    expect(request.request.body).toEqual({ ...person, ...contact, ...access });
    request.flush({ data: { id: 'customer-1' } }, { status: 201, statusText: 'Created' });
    expect(page.done()).toBe(true);
  });

  it('returns to the step of the field that the server rejected', async () => {
    const page = (await render(RegistrationPage)).componentInstance;
    page.form.setValue({ ...person, ...contact, ...access });
    page.step.set(2);
    page.next();
    http
      .expectOne('/api/v1/registration')
      .flush(
        { error: { code: 'VALIDATION_FAILED', errors: [{ field: 'phone', message: 'invalid' }] } },
        { status: 400, statusText: 'Bad Request' },
      );
    expect(page.step()).toBe(1);
    expect(page.form.controls['phone'].hasError('rejected')).toBe(true);
    expect(page.busy()).toBe(false);
  });

  it('asks for recovery without revealing whether the account exists', async () => {
    const fixture = await render(ForgotPasswordPage);
    fixture.componentInstance.form.setValue({ email: contact.email });
    fixture.componentInstance.submit();
    http.expectOne('/api/v1/auth/forgot').flush(null, { status: 204, statusText: 'No Content' });
    await fixture.whenStable();
    expect(fixture.nativeElement.textContent).toContain('Si existe una cuenta');
  });

  it('takes the token out of the address and checks the confirmation', async () => {
    const token = 'a'.repeat(64);
    window.history.replaceState({}, '', `/reset#${token}`);
    const page = (await render(ResetPasswordPage)).componentInstance;
    expect(window.location.hash).toBe('');
    page.form.setValue({ password: access.password, confirmation: 'Different1' });
    page.submit();
    http.expectNone('/api/v1/auth/reset');
    page.form.setValue({ password: access.password, confirmation: access.password });
    page.submit();
    const request = http.expectOne('/api/v1/auth/reset');
    expect(request.request.body).toEqual({ token, password: access.password });
    request.flush(null, { status: 204, statusText: 'No Content' });
    expect(page.done()).toBe(true);
  });
});
