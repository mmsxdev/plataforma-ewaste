package br.com.ewaste.shared.cripto;

/**
 * RSA feito à mão para o relatório de Teoria da Computação (docs/teoria-computacao.md, seção 3).
 *
 * <p>Não usa BigInteger nem biblioteca de criptografia. As três contas do RSA estão escritas aqui:
 * MDC pelo algoritmo de Euclides, inverso modular pelo Euclides estendido e potência modular por
 * quadrados sucessivos. A potência olha os bits do expoente, então faz cerca de 2·log2(e)
 * multiplicações em vez de e.
 *
 * <p>É amador de propósito: chave em {@code long}, fácil de fatorar, sem padding, e o texto é
 * cifrado letra por letra (a mesma letra sempre vira o mesmo número). Serve para conferir as contas
 * do relatório, não para proteger dado do sistema. Senha usa BCrypt e documento usa SHA-256.
 */
public final class RsaManual {

  /** Maior n em que n * n ainda cabe num long (a potência multiplica dois restos menores que n). */
  static final long MAIOR_N = 3_037_000_499L;

  private final long n;
  private final long e;
  private final long d;

  public RsaManual(long p, long q, long e) {
    if (!primo(p) || !primo(q) || p == q) {
      throw new IllegalArgumentException("p e q precisam ser primos e diferentes.");
    }
    if (p > MAIOR_N / q) {
      throw new IllegalArgumentException("p * q passa do limite do long.");
    }
    long phi = (p - 1) * (q - 1);
    if (e <= 1 || e >= phi || mdc(e, phi) != 1) {
      throw new IllegalArgumentException(
          "e precisa estar entre 1 e phi(n) e ser primo com phi(n).");
    }
    this.n = p * q;
    this.e = e;
    this.d = inverso(e, phi);
  }

  public long n() {
    return n;
  }

  public long e() {
    return e;
  }

  public long d() {
    return d;
  }

  /** c = m^e mod n. */
  public long cifrar(long m) {
    if (m < 0 || m >= n)
      throw new IllegalArgumentException("A mensagem precisa estar entre 0 e n-1.");
    return potencia(m, e, n);
  }

  /** m = c^d mod n. */
  public long decifrar(long c) {
    if (c < 0 || c >= n) throw new IllegalArgumentException("O bloco precisa estar entre 0 e n-1.");
    return potencia(c, d, n);
  }

  /** Cada caractere vira o seu código e é cifrado sozinho. Precisa de n maior que o código. */
  public long[] cifrarTexto(String texto) {
    long[] blocos = new long[texto.length()];
    for (int i = 0; i < texto.length(); i++) blocos[i] = cifrar(texto.charAt(i));
    return blocos;
  }

  public String decifrarTexto(long[] blocos) {
    StringBuilder texto = new StringBuilder();
    for (long c : blocos) texto.append((char) decifrar(c));
    return texto.toString();
  }

  /** Euclides: troca (a, b) por (b, a mod b) até o resto zerar. */
  static long mdc(long a, long b) {
    while (b != 0) {
      long resto = a % b;
      a = b;
      b = resto;
    }
    return a;
  }

  /**
   * Euclides estendido: acha x com a·x ≡ 1 (mod m). Guarda só o coeficiente de a (t), porque o de m
   * não é usado. Para a = 3 e m = 40 dá -13, que vira 27.
   */
  static long inverso(long a, long m) {
    long r0 = m, r1 = a % m;
    long t0 = 0, t1 = 1;
    while (r1 != 0) {
      long q = r0 / r1;
      long r2 = r0 - q * r1;
      r0 = r1;
      r1 = r2;
      long t2 = t0 - q * t1;
      t0 = t1;
      t1 = t2;
    }
    if (r0 != 1) throw new IllegalArgumentException(a + " não tem inverso módulo " + m + ".");
    return t0 < 0 ? t0 + m : t0;
  }

  /**
   * Quadrados sucessivos: a cada passo a base é elevada ao quadrado, e quando o bit do expoente é 1
   * ela entra no resultado. 13^27 com 27 = 16 + 8 + 2 + 1 usa 13^16, 13^8, 13^2 e 13^1.
   */
  static long potencia(long base, long expoente, long mod) {
    long resultado = 1 % mod;
    base %= mod;
    while (expoente > 0) {
      if ((expoente & 1) == 1) resultado = resultado * base % mod;
      base = base * base % mod;
      expoente >>= 1;
    }
    return resultado;
  }

  /** Divisão por tentativa até a raiz. Lento para primos grandes, suficiente aqui. */
  static boolean primo(long x) {
    if (x < 2) return false;
    for (long i = 2; i <= x / i; i++) {
      if (x % i == 0) return false;
    }
    return true;
  }
}
