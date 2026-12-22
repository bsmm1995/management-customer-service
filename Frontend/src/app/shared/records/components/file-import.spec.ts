import { TestBed } from '@angular/core/testing';
import { Validators } from '@angular/forms';
import { of } from 'rxjs';
import { Field } from '@shared/forms/field';
import { nameField } from '@shared/forms/fields';
import { FileImport } from './file-import';

/** Workbook with the rows "Caja A01, 0912" as text and "Caja B02, 34" with a number. */
const WORKBOOK =
  'UEsDBBQAAAAIADmqlV2TR0GDqgAAABQBAAATAAAAW0NvbnRlbnRfVHlwZXNdLnhtbHWPSQ7CMAxFrxJ5i9oUFgihpl0wnKAcIErdQaRJlJiq3J50WCFY2v99Pzkvp0GzEX3orRGwTzNgaJSte9MKeFT35ARlkVdvh4FF1AQBHZE7cx5Uh4MMqXVoYtJYP0iKo2+5k+opW+SHLDtyZQ2hoYTmG1DkV2zkSxO7TXG9aj3qAOyygrNLgHRO90pSzPlo6i9LshnS2FyY0PUu7CIA/KdhTv4Lth5f3iw+UEsDBBQAAAAIADmqlV0cSfe+pAAAABYBAAALAAAAX3JlbHMvLnJlbHONz8EOwiAMBuBXIb07pgdjzNguxmRXMx8AWcfIBiWAOt9ejs548Nj0/7+mVbPYmT0wRENOwLYogaFT1BunBVy78+YATV1dcJYpJ+JofGS54qKAMSV/5DyqEa2MBXl0eTNQsDLlMWjupZqkRr4ryz0PnwasTdb2AkLbb4F1L4//2DQMRuGJ1N2iSz9OfCWyLIPGJGCZ+ZPCdCOaiowCryu+erB+A1BLAwQUAAAACAA5qpVdsyRQDawAAAAFAQAADwAAAHhsL3dvcmtib29rLnhtbI2Pyw6CQAxFf2XSvQy6MIbw2BgT1uoHjFBgAjMl7fj4fCcge1ftTdtze/Pq4yb1QhZLvoB9koJC31BrfV/A/XbZnaAq8zfx+CAaVdz2UsAQwpxpLc2AzkhCM/o46YidCVFyr2VmNK0MiMFN+pCmR+2M9bASMv6HQV1nGzxT83TowwphnEyIv8pgZ4EyXxzkV5U3Dgu4glpk3cZEoDizseG63YMuc71d6C1U+QVQSwMEFAAAAAgAOaqVXfCmYoGmAAAAFwEAABoAAAB4bC9fcmVscy93b3JrYm9vay54bWwucmVsc43PSwrCMBAA0KuE2dtpXYhI025E6FbqAUI6TUqbD0n83d7gQiy4cDXM7w1Ttw+zsBuFODnLoSpKYGSlGyarOFz602YPbVOfaREpT0Q9+cjyio0cdEr+gBilJiNi4TzZ3BldMCLlNCj0Qs5CEW7Lcofh24C1ybqBQ+iGClj/9PSP7cZxknR08mrIph8n8O7CHDVRyqgIihKHTyniO1RFVgGbGlcfNi9QSwMEFAAAAAgAOaqVXeD9yMDZAAAA2AEAABgAAAB4bC93b3Jrc2hlZXRzL3NoZWV0MS54bWx9kWFOwzAMha8S5T9zmk4IUJppY+ICwAGsLqwZjVMlVsfxSSdUTWjdP/vlPX9ybDY/oRejS9lHamS1UlI4auPB07GRnx9vD09yY805pu/cOcei2Ck3smMeXgBy27mAeRUHR+XlK6aAXNp0hDwkh4dLKPSglXqEgJ6kNRdtj4zWpHgWqWCL2k7FtpKCG+mp9+TeORXdZ2vYEgZngK2BqYf2z79b8pcN/vmhsGagnoF6YcArnlBsVXULupRRz5W+A61naH0PulP6FnRKj7ZeGxivZ8PVb8J8JvsLUEsBAhQAFAAAAAgAOaqVXZNHQYOqAAAAFAEAABMAAAAAAAAAAAAAAIABAAAAAFtDb250ZW50X1R5cGVzXS54bWxQSwECFAAUAAAACAA5qpVdHEn3vqQAAAAWAQAACwAAAAAAAAAAAAAAgAHbAAAAX3JlbHMvLnJlbHNQSwECFAAUAAAACAA5qpVdsyRQDawAAAAFAQAADwAAAAAAAAAAAAAAgAGoAQAAeGwvd29ya2Jvb2sueG1sUEsBAhQAFAAAAAgAOaqVXfCmYoGmAAAAFwEAABoAAAAAAAAAAAAAAIABgQIAAHhsL19yZWxzL3dvcmtib29rLnhtbC5yZWxzUEsBAhQAFAAAAAgAOaqVXeD9yMDZAAAA2AEAABgAAAAAAAAAAAAAAIABXwMAAHhsL3dvcmtzaGVldHMvc2hlZXQxLnhtbFBLBQYAAAAABQAFAEUBAABuBAAAAAA=';

const code: Field = {
  key: 'code',
  label: 'Código',
  kind: 'text',
  validators: [Validators.pattern(/^\d+$/)],
};

async function load(name: string, content: BlobPart) {
  const saved: unknown[] = [];
  const fixture = TestBed.createComponent(FileImport);
  fixture.componentRef.setInput('action', {
    label: 'Crear',
    icon: 'pi pi-plus',
    groups: [{ fields: [nameField, code] }],
    run: (row: unknown) => of(saved.push(row)),
  });
  await fixture.whenStable();
  const file = new File([content], name);
  await fixture.componentInstance.upload({
    files: [file],
    value: '',
  } as unknown as HTMLInputElement);
  await fixture.whenStable();
  return { saved, text: fixture.nativeElement.textContent as string };
}

describe('file import', () => {
  it('registers the rows of an Excel workbook and keeps the leading zeros of its text cells', async () => {
    const content = Uint8Array.from(atob(WORKBOOK), (character) => character.charCodeAt(0));
    const { saved, text } = await load('cajas.XLSX', content);
    expect(saved).toEqual([
      { name: 'Caja A01', code: '0912' },
      { name: 'Caja B02', code: '34' },
    ]);
    expect(text).toContain('Filas registradas: 2.');
  });

  it('registers the rows of a CSV file', async () => {
    const { saved } = await load('cajas.csv', 'name,code\n"Caja, norte",0912\n\n');
    expect(saved).toEqual([{ name: 'Caja, norte', code: '0912' }]);
  });

  it('registers nothing when a row is invalid', async () => {
    const { saved, text } = await load('cajas.csv', 'name,code\nCaja A01,1\nCaja B02,x\n');
    expect(saved).toEqual([]);
    expect(text).toContain('Revisa la fila 3.');
  });

  it.each([
    ['cajas.xls', 'name,code', 'Selecciona un archivo Excel'],
    ['cajas.xlsx', 'not a workbook', 'Revisa el encabezado'],
    ['cajas.csv', 'code,name\n1,Caja', 'Revisa el encabezado'],
    ['cajas.csv', 'name,code\nCaja', 'Revisa el encabezado'],
  ])('explains why it rejects %s', async (name, content, reason) => {
    const { saved, text } = await load(name, content);
    expect(saved).toEqual([]);
    expect(text).toContain(reason);
  });
});
