package br.com.ewaste.shared.cripto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import org.junit.jupiter.api.Test;

class RsaManualTest {

  @Test
  void exemploDoRelatorioCifra7Em13EVoltaPara7() {
    RsaManual rsa = new RsaManual(5, 11, 3);

    assertThat(rsa.n()).isEqualTo(55);
    assertThat(rsa.d()).isEqualTo(27);
    assertThat(3 * 27 % 40).isEqualTo(1);
    assertThat(rsa.cifrar(7)).isEqualTo(13);
    assertThat(rsa.decifrar(13)).isEqualTo(7);
  }

  @Test
  void todaMensagemMenorQueNVoltaIgual() {
    RsaManual rsa = new RsaManual(5, 11, 3);

    for (long m = 0; m < 55; m++) {
      assertThat(rsa.decifrar(rsa.cifrar(m))).as("m = %d", m).isEqualTo(m);
    }
  }

  @Test
  void euclidesConfereComAsContasDoRelatorio() {
    assertThat(RsaManual.mdc(40, 3)).isEqualTo(1);
    assertThat(RsaManual.mdc(12, 18)).isEqualTo(6);
    assertThat(RsaManual.inverso(3, 40)).isEqualTo(27);
    assertThat(RsaManual.inverso(3, 11200)).isEqualTo(7467);
    assertThat(3 * 7467 % 11200).isEqualTo(1);
  }

  @Test
  void potenciaFeitaAMaoBateComOJava() {
    long[][] casos = {
      {7, 3, 55}, {13, 27, 55}, {2, 1_000_003, 11_413}, {123_456, 65_537, 2_147_483_647}
    };
    for (long[] c : casos) {
      long esperado =
          BigInteger.valueOf(c[0])
              .modPow(BigInteger.valueOf(c[1]), BigInteger.valueOf(c[2]))
              .longValue();
      assertThat(RsaManual.potencia(c[0], c[1], c[2])).isEqualTo(esperado);
    }
  }

  @Test
  void cifraEDecifraUmTextoLetraPorLetra() {
    RsaManual rsa = new RsaManual(101, 113, 3);

    long[] cifrado = rsa.cifrarTexto("E-Waste 2026");

    assertThat(rsa.decifrarTexto(cifrado)).isEqualTo("E-Waste 2026");
    // limite conhecido do modo letra por letra: o mesmo caractere sempre vira o mesmo número
    assertThat(cifrado[8]).isEqualTo(cifrado[10]);
  }

  @Test
  void recusaChaveOuMensagemInvalida() {
    assertThatThrownBy(() -> new RsaManual(4, 11, 3)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new RsaManual(5, 5, 3)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new RsaManual(5, 11, 5)).isInstanceOf(IllegalArgumentException.class);

    RsaManual rsa = new RsaManual(5, 11, 3);
    assertThatThrownBy(() -> rsa.cifrar(55)).isInstanceOf(IllegalArgumentException.class);
  }
}
