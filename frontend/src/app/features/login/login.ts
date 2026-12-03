import { ChangeDetectionStrategy, Component, inject, input, signal } from '@angular/core';
import { FormField, email, form, required, submit } from '@angular/forms/signals';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { mensagemDeErro, statusDe } from '../../core/api/erros';
import { AuthService } from '../../core/auth/auth.service';
import { erroDoCampo, mostrarErro, primeiraMensagem } from '../../shared/erro-de-campo';

@Component({
  selector: 'app-login',
  imports: [FormField, RouterLink, MatFormFieldModule, MatIconModule, MatInputModule, MatButtonModule, MatProgressBarModule],
  templateUrl: './login.html',
  styleUrl: './login.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Login {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly expirou = input<string>();
  readonly voltar = input<string>();

  protected readonly modelo = signal({ email: '', senha: '' });
  protected readonly formulario = form(this.modelo, (campo) => {
    required(campo.email, { message: 'Informe o e-mail' });
    email(campo.email, { message: 'E-mail inválido' });
    required(campo.senha, { message: 'Informe a senha' });
  });
  protected readonly erroGeral = signal<string | null>(null);

  protected readonly erroDoCampo = erroDoCampo;
  protected readonly mostrarErro = mostrarErro;
  protected readonly primeiraMensagem = primeiraMensagem;

  protected async entrar(evento: Event): Promise<void> {
    evento.preventDefault();
    await this.enviar();
  }

  protected async entrarComoDemo(): Promise<void> {
    this.modelo.set({ email: 'carla@exemplo.com', senha: 'atendente123' });
    await this.enviar();
  }

  private async enviar(): Promise<void> {
    this.erroGeral.set(null);
    await submit(this.formulario, async () => {
      const { email: emailDigitado, senha } = this.modelo();
      try {
        await firstValueFrom(this.auth.login(emailDigitado, senha));
        await this.router.navigateByUrl(this.destinoSeguro());
      } catch (erro) {
        this.erroGeral.set(
          statusDe(erro) === 401 ? 'E-mail ou senha inválidos.' : mensagemDeErro(erro),
        );
      }
      return undefined;
    });
  }

  // evita redirecionar para outro site
  private destinoSeguro(): string {
    const destino = this.voltar();
    return destino && destino.startsWith('/') && !destino.startsWith('//') ? destino : '/chamados';
  }
}
