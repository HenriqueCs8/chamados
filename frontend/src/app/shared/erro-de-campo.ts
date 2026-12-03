import { ErrorStateMatcher } from '@angular/material/core';
import { FieldTree } from '@angular/forms/signals';

// o mat-form-field não conhece o Signal Forms, então o erro é avisado por aqui
export function erroDoCampo(campo: FieldTree<unknown>): ErrorStateMatcher {
  return { isErrorState: () => mostrarErro(campo) };
}

export function mostrarErro(campo: FieldTree<unknown>): boolean {
  const estado = campo();
  return estado.touched() && estado.invalid();
}

export function primeiraMensagem(campo: FieldTree<unknown>): string {
  return campo().errors()[0]?.message ?? 'Campo inválido';
}
