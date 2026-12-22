import { Validators } from '@angular/forms';
import { Field, FieldGroup } from './field';

const NAME = /^[\p{L}\p{M}]+(?:[ '’-][\p{L}\p{M}]+)*$/u;
const TRIMMED = /^\S.*$/;
const MONEY = /^\d+(\.\d{1,2})?$/;

export const passwordRules = [
  { label: 'Entre 8 y 30 caracteres', pattern: /^.{8,30}$/ },
  { label: 'Una letra mayúscula', pattern: /[A-Z]/ },
  { label: 'Un número', pattern: /\d/ },
];

const trimmed = Validators.pattern(TRIMMED);
const address = {
  kind: 'text',
  maxLength: 100,
  validators: [Validators.minLength(20), Validators.maxLength(100), trimmed],
} as const;
const personName = {
  kind: 'text',
  half: true,
  error: 'Solo letras, espacios, guiones y apóstrofos.',
  validators: [Validators.pattern(NAME), Validators.maxLength(80)],
} as const;
const amount = {
  kind: 'money',
  hint: 'Mayor que cero, con dos decimales como máximo.',
  validators: [Validators.min(0.01), Validators.max(9_999_999.99), Validators.pattern(MONEY)],
} as const;

export const nameField: Field = {
  key: 'name',
  label: 'Nombre',
  kind: 'text',
  hint: 'Hasta 80 caracteres.',
  validators: [Validators.maxLength(80), trimmed],
};

export const usernameField: Field = {
  key: 'username',
  label: 'Usuario',
  kind: 'text',
  hint: 'Un nombre corto, no tu correo: de 8 a 20 letras y números, con al menos uno de cada tipo.',
  autocomplete: 'username',
  validators: [Validators.pattern(/^(?=.*[a-zA-Z])(?=.*\d)[a-zA-Z0-9]{8,20}$/)],
};

export const emailField: Field = {
  key: 'email',
  label: 'Correo electrónico',
  kind: 'text',
  hint: 'Por ejemplo, nombre@correo.com.',
  autocomplete: 'email',
  inputmode: 'email',
  validators: [Validators.email, Validators.maxLength(254)],
};

export const newPasswordField: Field = {
  key: 'password',
  label: 'Contraseña',
  kind: 'password',
  autocomplete: 'new-password',
  validators: passwordRules.map((rule) => Validators.pattern(rule.pattern)),
};

export const personGroup: FieldGroup = {
  title: 'Datos personales',
  description: 'Escríbelos como aparecen en el documento de identidad.',
  fields: [
    { ...personName, key: 'firstName', label: 'Nombres', autocomplete: 'given-name' },
    { ...personName, key: 'lastName', label: 'Apellidos', autocomplete: 'family-name' },
    {
      key: 'identification',
      label: 'Cédula o RUC',
      kind: 'text',
      hint: 'De 10 a 13 dígitos, sin guiones.',
      inputmode: 'numeric',
      autocomplete: 'off',
      validators: [Validators.pattern(/^\d{10,13}$/)],
    },
  ],
};

export const contactGroup: FieldGroup = {
  title: 'Contacto y domicilio',
  description: 'La dirección es donde se instalará el servicio.',
  fields: [
    { ...emailField, half: true },
    {
      key: 'phone',
      label: 'Teléfono celular',
      kind: 'text',
      half: true,
      hint: 'Comienza con 09 y tiene al menos 10 dígitos.',
      inputmode: 'tel',
      autocomplete: 'tel',
      validators: [Validators.pattern(/^09\d{8,13}$/)],
    },
    {
      ...address,
      key: 'address',
      label: 'Dirección',
      hint: 'Calles, número y ciudad. Al menos 20 caracteres.',
      autocomplete: 'street-address',
    },
    {
      ...address,
      key: 'addressReference',
      label: 'Referencia',
      hint: 'Un lugar conocido o el color de la casa. Al menos 20 caracteres.',
      autocomplete: 'off',
    },
  ],
};

export const amountField: Field = {
  ...amount,
  key: 'amount',
  label: 'Valor a pagar (USD)',
  hint: 'Uno o más meses completos del precio acordado en el contrato.',
};

export const planGroup: FieldGroup = {
  fields: [
    nameField,
    {
      key: 'description',
      label: 'Descripción',
      kind: 'text',
      hint: 'Hasta 256 caracteres.',
      validators: [Validators.maxLength(256), trimmed],
    },
    {
      key: 'equipment',
      label: 'Equipo incluido',
      kind: 'text',
      hint: 'Hasta 256 caracteres.',
      validators: [Validators.maxLength(256), trimmed],
    },
    {
      key: 'speedMbps',
      label: 'Velocidad (Mbps)',
      kind: 'number',
      half: true,
      hint: 'Número entero entre 1 y 100 000.',
      validators: [Validators.min(1), Validators.max(100_000), Validators.pattern(/^\d+$/)],
    },
    { ...amount, key: 'price', label: 'Precio mensual (USD)', half: true },
  ],
};
