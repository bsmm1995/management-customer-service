import { TestBed } from '@angular/core/testing';
import { RouterOutlet } from '@angular/router';
import { By } from '@angular/platform-browser';
import { App } from './app';
import { appConfig } from './app.config';

it('mounts the routing outlet', async () => {
  TestBed.configureTestingModule({ imports: [App], providers: appConfig.providers });
  const fixture = TestBed.createComponent(App);
  await fixture.whenStable();
  expect(fixture.debugElement.query(By.directive(RouterOutlet))).toBeTruthy();
});
