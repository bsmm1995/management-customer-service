import { TestBed } from '@angular/core/testing';
import { formatMoment } from '@shared/formatting/format';
import { DEFAULT_PAGE_SIZE, ListFooter, PageChange } from './list-footer';

const LOADED_AT = '2026-12-21T19:30:00Z';

async function render(total: number) {
  const fixture = TestBed.createComponent(ListFooter);
  fixture.componentRef.setInput('first', 0);
  fixture.componentRef.setInput('size', DEFAULT_PAGE_SIZE);
  fixture.componentRef.setInput('total', total);
  fixture.componentRef.setInput('loadedAt', LOADED_AT);
  await fixture.whenStable();
  return fixture;
}

describe('list footer', () => {
  it('shows the page and the load time even when everything fits on one page', async () => {
    const { nativeElement } = await render(3);
    expect(nativeElement.textContent).toContain('1–3 de 3');
    expect(nativeElement.textContent).toContain(formatMoment(LOADED_AT));
    expect(nativeElement.querySelector('time').getAttribute('datetime')).toBe(LOADED_AT);
  });

  it('asks for the next page', async () => {
    const fixture = await render(25);
    const changes: PageChange[] = [];
    fixture.componentInstance.pageChange.subscribe((change) => changes.push(change));
    fixture.nativeElement.querySelector('.p-paginator-next').click();
    expect(changes).toEqual([{ first: DEFAULT_PAGE_SIZE, size: DEFAULT_PAGE_SIZE }]);
  });
});
