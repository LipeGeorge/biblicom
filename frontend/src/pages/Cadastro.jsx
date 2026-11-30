import { useState } from 'react';
import { AlertCircle, BookOpen, Eye, EyeOff } from 'lucide-react';

function formatarCpf(valor) {
  const digitos = valor.replace(/\D/g, '').slice(0, 11);
  return digitos
    .replace(/^(\d{3})(\d)/, '$1.$2')
    .replace(/^(\d{3})\.(\d{3})(\d)/, '$1.$2.$3')
    .replace(/\.(\d{3})(\d)/, '.$1-$2');
}

function cpfValido(valor) {
  const cpf = valor.replace(/\D/g, '');
  if (cpf.length !== 11 || /^(\d)\1{10}$/.test(cpf)) {
    return false;
  }

  const calcularDigito = (digitos, pesoInicial) => {
    const soma = digitos
      .split('')
      .reduce((total, digito, indice) => total + Number(digito) * (pesoInicial - indice), 0);
    const resto = (soma * 10) % 11;
    return resto === 10 ? 0 : resto;
  };

  return calcularDigito(cpf.slice(0, 9), 10) === Number(cpf[9])
    && calcularDigito(cpf.slice(0, 10), 11) === Number(cpf[10]);
}

export function Cadastro({ onCadastro, onNavigate }) {
  const [nomeCompleto, setNomeCompleto] = useState('');
  const [cpf, setCpf] = useState('');
  const [senha, setSenha] = useState('');
  const [confirmarSenha, setConfirmarSenha] = useState('');
  const [mostrarSenha, setMostrarSenha] = useState(false);
  const [mostrarConfirmacao, setMostrarConfirmacao] = useState(false);
  const [erro, setErro] = useState('');
  const [sucesso, setSucesso] = useState(false);
  const [enviando, setEnviando] = useState(false);

  const handleSubmit = async (event) => {
    event.preventDefault();
    setErro('');

    if (nomeCompleto.trim().length < 3) {
      setErro('Informe seu nome completo com pelo menos 3 caracteres.');
      return;
    }
    if (!cpfValido(cpf)) {
      setErro('Informe um CPF válido.');
      return;
    }
    if (senha.length < 8) {
      setErro('A senha deve conter pelo menos 8 caracteres.');
      return;
    }
    if (senha !== confirmarSenha) {
      setErro('A confirmação deve ser igual à senha.');
      return;
    }

    setEnviando(true);
    try {
      await onCadastro(nomeCompleto.trim(), cpf.replace(/\D/g, ''), senha);
      setSucesso(true);
      window.setTimeout(() => onNavigate('/login'), 1500);
    } catch (error) {
      setErro(error.message || 'Não foi possível concluir o cadastro.');
    } finally {
      setEnviando(false);
    }
  };

  return (
    <div className="flex min-h-screen items-center justify-center bg-slate-100 p-4">
      <form
        onSubmit={handleSubmit}
        className="w-full max-w-md space-y-4 rounded-xl bg-white p-8 shadow-[0_2px_10px_rgba(15,23,42,0.08)]"
      >
        <h1 className="flex items-center gap-2 text-xl font-bold text-indigo-700">
          <BookOpen /> <span>Cadastro do Bibliotecário</span>
        </h1>
        <p className="text-sm text-slate-500">Crie sua conta para gerenciar a biblioteca</p>

        <div>
          <label htmlFor="cadastro-nome" className="block text-sm font-medium text-slate-700">
            Nome completo
          </label>
          <input
            id="cadastro-nome"
            required
            minLength={3}
            maxLength={150}
            autoComplete="name"
            placeholder="Digite seu nome completo"
            value={nomeCompleto}
            onChange={(event) => setNomeCompleto(event.target.value)}
            className="mt-1 w-full rounded-lg bg-slate-50 p-2 outline-none focus:ring-2 focus:ring-indigo-500"
          />
        </div>

        <div>
          <label htmlFor="cadastro-cpf" className="block text-sm font-medium text-slate-700">
            CPF
          </label>
          <input
            id="cadastro-cpf"
            required
            inputMode="numeric"
            autoComplete="off"
            placeholder="000.000.000-00"
            value={cpf}
            onChange={(event) => setCpf(formatarCpf(event.target.value))}
            className="mt-1 w-full rounded-lg bg-slate-50 p-2 outline-none focus:ring-2 focus:ring-indigo-500"
          />
        </div>

        <div>
          <label htmlFor="cadastro-senha" className="block text-sm font-medium text-slate-700">
            Senha
          </label>
          <div className="relative mt-1">
            <input
              id="cadastro-senha"
              required
              minLength={8}
              maxLength={72}
              type={mostrarSenha ? 'text' : 'password'}
              autoComplete="new-password"
              placeholder="Crie uma senha (mínimo 8 caracteres)"
              value={senha}
              onChange={(event) => setSenha(event.target.value)}
              className="w-full rounded-lg bg-slate-50 p-2 pr-10 outline-none focus:ring-2 focus:ring-indigo-500"
            />
            <button
              type="button"
              onClick={() => setMostrarSenha((visivel) => !visivel)}
              className="absolute inset-y-0 right-0 flex w-10 items-center justify-center text-slate-500 hover:text-indigo-600"
              aria-label={mostrarSenha ? 'Ocultar senha' : 'Mostrar senha'}
            >
              {mostrarSenha ? <EyeOff size={18} /> : <Eye size={18} />}
            </button>
          </div>
        </div>

        <div>
          <label htmlFor="cadastro-confirmar-senha" className="block text-sm font-medium text-slate-700">
            Confirmar senha
          </label>
          <div className="relative mt-1">
            <input
              id="cadastro-confirmar-senha"
              required
              minLength={8}
              maxLength={72}
              type={mostrarConfirmacao ? 'text' : 'password'}
              autoComplete="new-password"
              placeholder="Digite a senha novamente"
              value={confirmarSenha}
              onChange={(event) => setConfirmarSenha(event.target.value)}
              className="w-full rounded-lg bg-slate-50 p-2 pr-10 outline-none focus:ring-2 focus:ring-indigo-500"
            />
            <button
              type="button"
              onClick={() => setMostrarConfirmacao((visivel) => !visivel)}
              className="absolute inset-y-0 right-0 flex w-10 items-center justify-center text-slate-500 hover:text-indigo-600"
              aria-label={mostrarConfirmacao ? 'Ocultar confirmação de senha' : 'Mostrar confirmação de senha'}
            >
              {mostrarConfirmacao ? <EyeOff size={18} /> : <Eye size={18} />}
            </button>
          </div>
          {confirmarSenha && senha !== confirmarSenha && (
            <p className="mt-1 text-xs text-red-600">As senhas não coincidem.</p>
          )}
        </div>

        {erro && (
          <p role="alert" className="flex items-center gap-2 rounded-lg bg-red-50 px-3 py-2 text-sm text-red-600">
            <AlertCircle size={16} /> {erro}
          </p>
        )}
        {sucesso && (
          <p role="status" className="rounded-lg bg-green-50 px-3 py-2 text-sm text-green-700">
            Cadastro realizado com sucesso. Redirecionando para o login...
          </p>
        )}

        <button
          type="submit"
          disabled={enviando || sucesso}
          className="w-full rounded-lg bg-indigo-600 py-2 font-medium text-white hover:bg-indigo-700 disabled:cursor-not-allowed disabled:opacity-70"
        >
          {enviando ? 'Cadastrando...' : 'Cadastrar'}
        </button>
        <p className="text-center text-sm text-slate-500">
          Já possui conta?{' '}
          <a
            href="/login"
            onClick={(event) => {
              event.preventDefault();
              onNavigate('/login');
            }}
            className="font-medium text-indigo-600 hover:text-indigo-700"
          >
            Faça login
          </a>
        </p>
      </form>
    </div>
  );
}
