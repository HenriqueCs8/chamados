import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormField, email, form, maxLength, minLength, required, submit, validate } from '@angular/forms/signals';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { mensagemDeErro, problemaDe } from '../../core/api/erros';
import { AuthService } from '../../core/auth/auth.service';
import { erroDoCampo, mostrarErro, primeiraMensagem } from '../../shared/erro-de-campo';

@Component({
  selector: 'app-cadastro',
  imports: [FormField, RouterLink, MatFormFieldModule, MatIconModule, MatInputModule, MatButtonModule, MatProgressBarModule],
  templateUrl: './cadastro.html',
  styleUrl: '../login/login.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Cadastro {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly modelo = signal({ nome: '', email: '', senha: '', confirmacao: '' });
  protected readonly formulario = form(this.modelo, (campo) => {
    required(campo.nome, { message: 'Informe seu nome' });
    minLength(campo.nome, 2, { message: 'Nome muito curto' });
    maxLength(campo.nome, 120, { message: 'No máximo 120 caracteres' });
    required(campo.email, { message: 'Informe o e-mail' });
    email(campo.email, { message: 'E-mail inválido' });
    required(campo.senha, { message: 'Crie uma senha' });
    minLength(campo.senha, 8, { message: 'A senha precisa de pelo menos 8 caracteres' });
    maxLength(campo.senha, 72, { message: 'No máximo 72 caracteres' });
    validate(campo.confirmacao, ({ value, valueOf }) =>
      value() === valueOf(campo.senha) ? undefined : { kind: 'diferente', message: 'As senhas não conferem' },
    );
  });
  protected readonly erroGeral = signal<string | null>(null);

  protected readonly erroDoCampo = erroDoCampo;
  protected readonly mostrarErro = mostrarErro;
  protected readonly primeiraMensagem = primeiraMensagem;

  protected async criarConta(evento: Event): Promise<void> {
    evento.preventDefault();
    this.erroGeral.set(null);
    await submit(this.formulario, async () => {
      const { nome, email: emailDigitado, senha } = this.modelo();
      try {
        await firstValueFrom(this.auth.cadastrar(nome, emailDigitado, senha));
        await firstValueFrom(this.auth.login(emailDigitado, senha));
        await this.router.navigate(['/chamados']);
        return undefined;
      } catch (erro) {
        if (problemaDe(erro)?.type === '/erros/email-duplicado') {
          return { kind: 'servidor', message: 'Este e-mail já tem cadastro', fieldTree: this.formulario.email };
        }
        this.erroGeral.set(mensagemDeErro(erro));
        return undefined;
      }
    });
  }
}
