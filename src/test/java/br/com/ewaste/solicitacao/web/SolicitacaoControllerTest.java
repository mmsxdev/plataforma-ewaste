package br.com.ewaste.solicitacao.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import br.com.ewaste.rastreio.api.RastreioConsulta;
import br.com.ewaste.roteamento.api.AlertaConsulta;
import br.com.ewaste.shared.security.SecurityConfig;
import br.com.ewaste.solicitacao.dominio.Solicitacao;
import br.com.ewaste.solicitacao.dominio.SolicitacaoNaoEncontradaException;
import br.com.ewaste.solicitacao.dominio.TipoResiduo;
import br.com.ewaste.solicitacao.servico.SolicitacaoService;
import br.com.ewaste.usuario.api.EmpresaConsulta;
import br.com.ewaste.usuario.api.PerfilUsuario;
import br.com.ewaste.usuario.api.UsuarioAtual;
import br.com.ewaste.usuario.api.UsuarioLogado;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Telas da geradora: validação do formulário, matriz de acesso por perfil e dono do recurso. */
@WebMvcTest(SolicitacaoController.class)
@Import({SecurityConfig.class, DatasSolicitacao.class})
class SolicitacaoControllerTest {

  static final long GERADORA = 1L;

  @Autowired MockMvc mvc;
  @MockitoBean SolicitacaoService servico;
  @MockitoBean UsuarioAtual usuarioAtual;
  @MockitoBean EmpresaConsulta empresas;
  @MockitoBean AlertaConsulta alertas;
  @MockitoBean RastreioConsulta rastreio;
  @MockitoBean br.com.ewaste.mapa.api.PontosColeta pontos;

  static final String SEM_COLETORA = "Nenhuma coletora apta na sua região no momento.";

  @BeforeEach
  void geradoraLogada() {
    when(usuarioAtual.atual())
        .thenReturn(new UsuarioLogado(2L, GERADORA, "Gabriela", PerfilUsuario.GERADORA));
  }

  // ---- Formulário ----

  @Test
  void formularioAbreComUmaLinhaDeEquipamento() throws Exception {
    mvc.perform(get("/geradora/solicitacoes/nova").with(geradora()))
        .andExpect(status().isOk())
        .andExpect(view().name("solicitacao/nova"))
        .andExpect(content().string(containsString("itens[0].tipoResiduo")))
        .andExpect(content().string(not(containsString("itens[1].tipoResiduo"))));
  }

  @Test
  void primeiroBotaoDeEnvioCriaSolicitacaoSemAcaoDeRemocao() throws Exception {
    String html =
        mvc.perform(get("/geradora/solicitacoes/nova").with(geradora()))
            .andReturn()
            .getResponse()
            .getContentAsString();
    var primeiro =
        java.util.regex.Pattern.compile("<button[^>]*type=\"submit\"[^>]*>[^<]*</button>")
            .matcher(html.substring(html.indexOf("<main")));
    assertThat(primeiro.find()).isTrue();
    assertThat(primeiro.group())
        .contains("Criar solicitação")
        .doesNotContain(
            "removerEquipamento", "adicionarEquipamento", "formnovalidate", "disabled", "hidden");
  }

  @Test
  void postValidoSalvaComAGeradoraDaSessaoERedirecionaParaODetalhe() throws Exception {
    when(servico.criar(any())).thenReturn(42L);

    mvc.perform(valido().param("geradoraId", "999")) // tentativa de forjar a geradora: ignorada
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/geradora/solicitacoes/42"));

    var captor = ArgumentCaptor.forClass(Solicitacao.class);
    verify(servico).criar(captor.capture());
    Solicitacao salva = captor.getValue();
    assertThat(salva.getGeradoraId()).isEqualTo(GERADORA);
    assertThat(salva.getPesoEstimadoKg()).isEqualByComparingTo("250");
    assertThat(salva.getUf()).isEqualTo("SP");
    assertThat(salva.getItens()).hasSize(1); // somente o equipamento preenchido é salvo
    assertThat(salva.getItens().get(0).getTipoResiduo()).isEqualTo(TipoResiduo.INFORMATICA);
  }

  @Test
  void ufComEspacosEmVoltaEhAceitaESalvaSemEles() throws Exception {
    when(servico.criar(any())).thenReturn(42L);

    mvc.perform(valido("uf", " sp ", "cidade", " São Paulo "))
        .andExpect(redirectedUrl("/geradora/solicitacoes/42"));

    var captor = ArgumentCaptor.forClass(Solicitacao.class);
    verify(servico).criar(captor.capture());
    assertThat(captor.getValue().getUf()).isEqualTo("SP");
    assertThat(captor.getValue().getCidade()).isEqualTo("São Paulo");
  }

  @Test
  void ufComTresLetrasEhRecusada() throws Exception {
    mvc.perform(valido("uf", "SPX")).andExpect(model().attributeHasFieldErrors("form", "uf"));
    verify(servico, never()).criar(any());
  }

  @Test
  void pesoZeroERecusadoNaPropriaTela() throws Exception {
    mvc.perform(valido("pesoEstimadoKg", "0"))
        .andExpect(status().isOk())
        .andExpect(view().name("solicitacao/nova"))
        .andExpect(model().attributeHasFieldErrors("form", "pesoEstimadoKg"))
        .andExpect(content().string(containsString("O peso estimado deve ser maior que zero.")));
    verify(servico, never()).criar(any());
  }

  @Test
  void pesoNegativoERecusado() throws Exception {
    mvc.perform(valido("pesoEstimadoKg", "-5"))
        .andExpect(model().attributeHasFieldErrors("form", "pesoEstimadoKg"));
    verify(servico, never()).criar(any());
  }

  @Test
  void errosFicamAssociadosAosCamposParaLeitorDeTela() throws Exception {
    String html =
        mvc.perform(valido("pesoEstimadoKg", "0", "uf", "SPX", "itens[0].quantidade", "0"))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

    assertThat(html).containsPattern("<p class=\"error-box\" role=\"alert\" tabindex=\"-1\"");
    assertThat(campo(html, "pesoEstimadoKg"))
        .contains("aria-invalid=\"true\"", "aria-describedby=\"pesoEstimadoKg-erro\"");
    assertThat(campo(html, "uf")).contains("aria-invalid=\"true\"", "aria-describedby=\"uf-erro\"");
    assertThat(campo(html, "itens[0].quantidade"))
        .contains("aria-invalid=\"true\"", "aria-describedby=\"itens0.quantidade-erro\"");
    assertThat(html)
        .contains("id=\"pesoEstimadoKg-erro\"", "id=\"uf-erro\"", "id=\"itens0.quantidade-erro\"");
    assertThat(campo(html, "cidade")).doesNotContain("aria-invalid", "aria-describedby");
    assertThat(campo(html, "latitude"))
        .doesNotContain("aria-invalid")
        .contains("aria-describedby=\"coordenadas-ajuda\"");
  }

  @Test
  void coordenadasAusentesFicamAssociadasAAjudaEAoErro() throws Exception {
    String html =
        mvc.perform(valido("latitude", "", "longitude", ""))
            .andReturn()
            .getResponse()
            .getContentAsString();

    assertThat(campo(html, "latitude"))
        .contains("aria-invalid=\"true\"", "aria-describedby=\"coordenadas-ajuda latitude-erro\"");
    assertThat(campo(html, "longitude"))
        .contains("aria-invalid=\"true\"", "aria-describedby=\"coordenadas-ajuda longitude-erro\"");
    assertThat(html).contains("id=\"latitude-erro\"", "id=\"longitude-erro\"");
  }

  /** Tag de abertura do campo com o {@code name} informado. */
  private static String campo(String html, String nome) {
    var tag =
        java.util.regex.Pattern.compile(
                "<(?:input|select)[^>]*name=\"" + java.util.regex.Pattern.quote(nome) + "\"[^>]*>")
            .matcher(html);
    assertThat(tag.find()).as("campo %s na página", nome).isTrue();
    return tag.group();
  }

  @Test
  void semLocalERecusadoEMantemOQueFoiDigitado() throws Exception {
    mvc.perform(valido("latitude", "", "longitude", ""))
        .andExpect(status().isOk())
        .andExpect(model().attributeHasFieldErrors("form", "latitude", "longitude"))
        .andExpect(content().string(containsString("value=\"250\"")));
    verify(servico, never()).criar(any());
  }

  @Test
  void semItensERecusado() throws Exception {
    mvc.perform(
            valido(
                "itens[0].identificacao",
                "",
                "itens[0].tipoResiduo",
                "",
                "itens[0].quantidade",
                "",
                "itens[0].pesoKg",
                ""))
        .andExpect(status().isOk())
        .andExpect(model().attributeHasFieldErrors("form", "itensPreenchidos"))
        .andExpect(content().string(containsString("Informe pelo menos um equipamento ou grupo.")));
    verify(servico, never()).criar(any());
  }

  @Test
  void itemIncompletoERecusado() throws Exception {
    mvc.perform(valido("itens[0].pesoKg", ""))
        .andExpect(model().attributeHasFieldErrors("form", "itens[0].completo"));
    verify(servico, never()).criar(any());
  }

  @Test
  void itemSemIdentificacaoERecusadoAntesDeChamarServico() throws Exception {
    mvc.perform(valido("itens[0].identificacao", "   "))
        .andExpect(status().isOk())
        .andExpect(model().attributeHasFieldErrors("form", "itens[0].completo"))
        .andExpect(content().string(containsString("Preencha identificação")));
    verify(servico, never()).criar(any());
  }

  @Test
  void midiasSemQuantidadeSaoRecusadas() throws Exception {
    mvc.perform(valido("contemMidias", "true"))
        .andExpect(model().attributeHasFieldErrors("form", "qtdMidiasValida"));
    verify(servico, never()).criar(any());
  }

  @Test
  void cincoEquipamentosSaoSalvosNaMesmaSolicitacao() throws Exception {
    when(servico.criar(any())).thenReturn(42L);
    var pedido =
        valido("itens[0].identificacao", "Smartphones", "itens[0].tipoResiduo", "TELEFONIA");
    String[] nomes = {"Tablets", "Impressoras", "Scanners", "Monitores"};
    for (int i = 1; i < 5; i++) {
      pedido.param("itens[" + i + "].identificacao", nomes[i - 1]);
      pedido.param("itens[" + i + "].tipoResiduo", "INFORMATICA");
      pedido.param("itens[" + i + "].quantidade", "2");
      pedido.param("itens[" + i + "].pesoKg", "10");
    }
    mvc.perform(pedido).andExpect(redirectedUrl("/geradora/solicitacoes/42"));
    var captor = ArgumentCaptor.forClass(Solicitacao.class);
    verify(servico).criar(captor.capture());
    assertThat(captor.getValue().getItens())
        .extracting(i -> i.getIdentificacao())
        .containsExactly("Smartphones", "Tablets", "Impressoras", "Scanners", "Monitores");
  }

  @Test
  void adicionarLinhaSemJavascriptPreservaDadosSemPersistir() throws Exception {
    mvc.perform(valido("pesoEstimadoKg", "").param("adicionarEquipamento", ""))
        .andExpect(status().isOk())
        .andExpect(view().name("solicitacao/nova"))
        .andExpect(content().string(containsString("itens[1].identificacao")))
        .andExpect(content().string(containsString("Computadores fict&iacute;cios")))
        .andExpect(model().attributeHasNoErrors("form"));
    verify(servico, never()).criar(any());
  }

  @Test
  void removerLinhaSemJavascriptPreservaEquipamentoRestante() throws Exception {
    mvc.perform(
            valido()
                .param("removerEquipamento", "0")
                .param("itens[1].identificacao", "Monitores")
                .param("itens[1].tipoResiduo", "INFORMATICA")
                .param("itens[1].quantidade", "2")
                .param("itens[1].pesoKg", "invalido"))
        .andExpect(status().isOk())
        .andExpect(view().name("solicitacao/nova"))
        .andExpect(content().string(containsString("Monitores")))
        .andExpect(content().string(containsString("value=\"invalido\"")))
        .andExpect(content().string(not(containsString("Computadores fict&iacute;cios"))))
        .andExpect(model().attributeHasFieldErrors("form", "itens[0].pesoKg"));
    verify(servico, never()).criar(any());
  }

  @Test
  void quintaLinhaIncompletaPreservaTodasAsLinhas() throws Exception {
    mvc.perform(valido().param("itens[4].identificacao", "Monitores"))
        .andExpect(status().isOk())
        .andExpect(model().attributeHasFieldErrors("form", "itens[4].completo"))
        .andExpect(content().string(containsString("itens[4].identificacao")))
        .andExpect(content().string(containsString("Monitores")));
    verify(servico, never()).criar(any());
  }

  @Test
  void vigesimaPrimeiraLinhaERecusadaSemPersistir() throws Exception {
    mvc.perform(valido().param("itens[20].identificacao", "Além do limite"))
        .andExpect(status().isBadRequest());
    verify(servico, never()).criar(any());
  }

  @Test
  void adicionarNaoUltrapassaVinteLinhas() throws Exception {
    mvc.perform(
            valido()
                .param("itens[19].identificacao", "Monitores")
                .param("adicionarEquipamento", ""))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("itens[19].identificacao")))
        .andExpect(content().string(not(containsString("itens[20].identificacao"))));
    verify(servico, never()).criar(any());
  }

  @Test
  void vinteEquipamentosCompletosSaoAceitos() throws Exception {
    when(servico.criar(any())).thenReturn(42L);
    var pedido = valido();
    for (int i = 1; i < 20; i++) {
      pedido
          .param("itens[" + i + "].identificacao", "Monitores " + i)
          .param("itens[" + i + "].tipoResiduo", "INFORMATICA")
          .param("itens[" + i + "].quantidade", "1")
          .param("itens[" + i + "].pesoKg", "10");
    }
    mvc.perform(pedido).andExpect(redirectedUrl("/geradora/solicitacoes/42"));
    var captor = ArgumentCaptor.forClass(Solicitacao.class);
    verify(servico).criar(captor.capture());
    assertThat(captor.getValue().getItens()).hasSize(20);
  }

  @Test
  void removerUnicaLinhaMantemDadosSemPersistir() throws Exception {
    mvc.perform(valido().param("removerEquipamento", "0"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("itens[0].identificacao")))
        .andExpect(content().string(containsString("Computadores fict&iacute;cios")));
    verify(servico, never()).criar(any());
  }

  @Test
  void indiceMuitoGrandeOuNegativoERecusadoAntesDoBinding() throws Exception {
    for (String indice : List.of("999999999999999999999", "-1")) {
      mvc.perform(valido().param("itens[" + indice + "].identificacao", "Monitores"))
          .andExpect(status().isBadRequest());
    }
    verify(servico, never()).criar(any());
  }

  // ---- Lista e detalhe (dono do recurso) ----

  @Test
  void listaPedeSoAsSolicitacoesDaEmpresaLogada() throws Exception {
    when(servico.listarDaGeradora(GERADORA)).thenReturn(List.of(solicitacao()));

    mvc.perform(get("/geradora/solicitacoes").with(geradora()))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("São Paulo/SP")));
    verify(servico).listarDaGeradora(GERADORA);
  }

  @Test
  void detalheMostraOsDadosDaPropriaSolicitacao() throws Exception {
    when(servico.buscarDaGeradora(7L, GERADORA)).thenReturn(solicitacao());
    when(alertas.contarAlertas(7L)).thenReturn(2L);

    mvc.perform(get("/geradora/solicitacoes/7").with(geradora()))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("250,00 kg")))
        .andExpect(content().string(containsString("Aguardando o aceite de uma coletora")))
        .andExpect(content().string(not(containsString(SEM_COLETORA))))
        .andExpect(content().string(containsString("id=\"linha-do-tempo\"")));
  }

  @Test
  void detalheAvisaQuandoNenhumaColetoraFoiAlertada() throws Exception {
    when(servico.buscarDaGeradora(7L, GERADORA)).thenReturn(solicitacao());
    when(alertas.contarAlertas(7L)).thenReturn(0L);

    mvc.perform(get("/geradora/solicitacoes/7").with(geradora()))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString(SEM_COLETORA)));
  }

  @Test
  void detalheDeSolicitacaoDeOutraEmpresaResponde404() throws Exception {
    when(servico.buscarDaGeradora(eq(8L), anyLong()))
        .thenThrow(new SolicitacaoNaoEncontradaException(8L));

    mvc.perform(get("/geradora/solicitacoes/8").with(geradora())).andExpect(status().isNotFound());
  }

  // ---- Matriz de acesso (SecurityConfig) ----

  @Test
  void coletoraRecebe403NasRotasDaGeradora() throws Exception {
    mvc.perform(get("/geradora/solicitacoes").with(user("c").roles("COLETORA")))
        .andExpect(status().isForbidden());
    mvc.perform(valido().with(user("c").roles("COLETORA"))).andExpect(status().isForbidden());
    verify(servico, never()).criar(any());
  }

  @Test
  void anonimoEhLevadoAoLogin() throws Exception {
    mvc.perform(get("/geradora/solicitacoes"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrlPattern("**/login"));
  }

  // ---- Auxiliares ----

  private static org.springframework.test.web.servlet.request.RequestPostProcessor geradora() {
    return user("geradora@teste.com").roles("GERADORA");
  }

  /**
   * POST com um formulário válido. Cada teste passa pares (campo, valor) que SUBSTITUEM o padrão:
   * {@code param()} do MockMvc acrescentaria um segundo valor em vez de trocar o primeiro.
   */
  private MockHttpServletRequestBuilder valido(String... sobrescritas) {
    Map<String, String> campos = new LinkedHashMap<>();
    campos.put("descricao", "Computadores antigos");
    campos.put("pesoEstimadoKg", "250");
    campos.put("endereco", "Av. Paulista, 1000");
    campos.put("cidade", "São Paulo");
    campos.put("uf", "sp");
    campos.put("latitude", "-23.5614");
    campos.put("longitude", "-46.6559");
    campos.put("itens[0].identificacao", "Computadores fictícios");
    campos.put("itens[0].tipoResiduo", "INFORMATICA");
    campos.put("itens[0].quantidade", "10");
    campos.put("itens[0].pesoKg", "250");
    for (int i = 0; i < sobrescritas.length; i += 2) {
      campos.put(sobrescritas[i], sobrescritas[i + 1]);
    }
    var requisicao = post("/geradora/solicitacoes").with(geradora()).with(csrf());
    campos.forEach(requisicao::param);
    return requisicao;
  }

  private static Solicitacao solicitacao() {
    Solicitacao s =
        Solicitacao.abrir(
            GERADORA,
            "PCs",
            new BigDecimal("250"),
            false,
            0,
            null,
            "São Paulo",
            "SP",
            -23.56,
            -46.65);
    s.adicionarItem(TipoResiduo.INFORMATICA, 10, new BigDecimal("250"));
    return s;
  }
}
