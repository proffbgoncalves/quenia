package br.edu.compiladores.quenya.analise.semantica.tipos;

import static br.edu.compiladores.quenya.analise.semantica.Arvores.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.compiladores.quenya.analise.semantica.nomes.ResolvedorNomes;
import br.edu.compiladores.quenya.analise.semantica.nomes.ResultadoNomes;
import br.edu.compiladores.quenya.analise.semantica.tipo.TipoSemantico;
import br.edu.compiladores.quenya.ast.AST;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

public class VerificadorTiposTest {

    // auxiliares

    private static ResultadoTipos verificar(AST.Programa programa) {
        ResultadoNomes nomes = new ResolvedorNomes().analisar(programa);
        assertTrue(nomes.semErrosDeNomes(), "o teste deveria passar pela passada de nomes: " + nomes.problemas());
        return new VerificadorTipos().analisar(programa, nomes);
    }

    
    private static ResultadoTipos verificarExpressao(AST.Expressao expressao) {
        AST.Programa programa = comSetup(imprimir(expressao));
        ResultadoNomes nomes = new ResolvedorNomes().analisar(programa);
        return new VerificadorTipos().analisar(expressao, nomes);
    }

    private static boolean temErro(ResultadoTipos resultado, String trecho) {
        return resultado.problemas().stream().anyMatch(p -> p.mensagem().contains(trecho));
    }

    private static AST.Programa comGlobais(List<AST.Declaracao> globais, AST.Comando... setup) {
        return programa(List.of(), globais, List.of(), bloco(setup), bloco());
    }

    private static final TipoSemantico INT16 = new TipoSemantico.Inteiro(16);
    private static final TipoSemantico BYTE8 = new TipoSemantico.Octeto(8);

    // literais

    @Test
    public void deveRetornarNumeralParaLiteralInteiro() {
        AST.Literal dois = inteiro("2");
        ResultadoTipos tipos = verificarExpressao(dois);
        assertTrue(tipos.semErrosNestaEtapa());
        assertEquals(TipoSemantico.Basico.NUMERAL, tipos.tipoDe(dois).get());
    }

    @Test
    public void deveRetornarTipoDeLiteraisSimples() {
        AST.Literal f = decimal("2.0");
        assertEquals(TipoSemantico.Basico.FLOAT, verificarExpressao(f).tipoDe(f).get());
        AST.Literal t = verdadeiro();
        assertEquals(TipoSemantico.Basico.BOOL, verificarExpressao(t).tipoDe(t).get());
        AST.Literal h = alto();
        assertEquals(TipoSemantico.Basico.LEVEL, verificarExpressao(h).tipoDe(h).get());
        AST.Literal s = texto("oi");
        assertEquals(TipoSemantico.Basico.TEXT, verificarExpressao(s).tipoDe(s).get());
        AST.Literal ms = new AST.Literal(P, "MILLIS", "millis");
        assertEquals(TipoSemantico.Basico.TIME, verificarExpressao(ms).tipoDe(ms).get());
    }

    @Test
    public void deveAcusarCategoriaDeLiteralDesconhecida() {
        AST.Literal estranho = new AST.Literal(P, "BLABLA", "x");
        ResultadoTipos tipos = verificarExpressao(estranho);
        assertFalse(tipos.semErrosNestaEtapa());
        assertEquals(TipoSemantico.Basico.ERRO, tipos.tipoDe(estranho).get());
    }

    // operadores

    @Test
    public void deveSomarInteirosDoMesmoTipo() {
        AST.Binaria soma = binaria("PLUS", nome("a"), nome("a"));
        AST.Programa programa = programa(List.of(), List.<AST.Declaracao>of(variavel("INT_TYPE", "16", "a", inteiro("1"))),
                List.of(), bloco(imprimir(soma)), bloco());
        ResultadoTipos tipos = verificar(programa);
        assertTrue(tipos.semErrosNestaEtapa());
        assertEquals(INT16, tipos.tipoDe(soma).get());
    }

    @Test
    public void naoDevePromoverTiposDiferentes() {
        AST.Binaria soma = binaria("PLUS", nome("a"), nome("b"));
        AST.Programa programa = programa(List.of(),
                List.<AST.Declaracao>of(variavel("INT_TYPE", "16", "a", inteiro("1")),
                        variavel("INT_TYPE", "8", "b", inteiro("1"))),
                List.of(), bloco(imprimir(soma)), bloco());
        ResultadoTipos tipos = verificar(programa);
        assertTrue(temErro(tipos, "Operador PLUS incompatível com INT<16> e INT<8>"));
        assertEquals(TipoSemantico.Basico.ERRO, tipos.tipoDe(soma).get());
    }

    @Test
    public void naoDeveSomarFloatComInteiro() {
        AST.Binaria soma = binaria("PLUS", nome("f"), nome("i"));
        AST.Programa programa = programa(List.of(),
                List.<AST.Declaracao>of(variavel("FLOAT", null, "f", decimal("1.0")),
                        variavel("INT_TYPE", "16", "i", inteiro("1"))),
                List.of(), bloco(imprimir(soma)), bloco());
        assertTrue(temErro(verificar(programa), "Operador PLUS incompatível com FLOAT e INT<16>"));
    }

    @Test
    public void literalDaContaAdotaOTipoDoOutroLado() {
        AST.Literal um = inteiro("1");
        AST.Binaria soma = binaria("PLUS", nome("b"), um);
        AST.Programa programa = programa(List.of(),
                List.<AST.Declaracao>of(variavel("BYTE_TYPE", "8", "b", inteiro("1"))),
                List.of(), bloco(imprimir(soma)), bloco());
        ResultadoTipos tipos = verificar(programa);
        assertTrue(tipos.semErrosNestaEtapa());
        assertEquals(BYTE8, tipos.tipoDe(soma).get());
        assertEquals(BYTE8, tipos.conversaoDe(um).get());
    }

    @Test
    public void deveAcusarLiteralForaDaFaixaNaConta() {
        AST.Binaria soma = binaria("PLUS", nome("b"), inteiro("300"));
        AST.Programa programa = programa(List.of(),
                List.<AST.Declaracao>of(variavel("BYTE_TYPE", "8", "b", inteiro("1"))),
                List.of(), bloco(imprimir(soma)), bloco());
        assertTrue(temErro(verificar(programa), "Literal fora da faixa de BYTE<8>: 300"));
    }

    @Test
    public void deveComparTempoComTempo() {
        AST.Binaria cmp = binaria("GT", new AST.Literal(P, "MILLIS", "millis"), new AST.Tempo(P, "1", "2"));
        ResultadoTipos tipos = verificarExpressao(cmp);
        assertTrue(tipos.semErrosNestaEtapa());
        assertEquals(TipoSemantico.Basico.BOOL, tipos.tipoDe(cmp).get());
    }

    @Test
    public void deveCompararNivelComNivel() {
        AST.Binaria cmp = binaria("EQ", alto(), alto());
        assertEquals(TipoSemantico.Basico.BOOL, verificarExpressao(cmp).tipoDe(cmp).get());
    }

    @Test
    public void deveExigirBoolNosOperadoresLogicos() {
        AST.Binaria e = binaria("AND", verdadeiro(), inteiro("1"));
        assertTrue(temErro(verificarExpressao(e), "Operador AND incompatível com BOOL e NUMERAL"));
    }

    @Test
    public void naoDeveGerarErroEmCascata() {
        AST.Binaria interna = binaria("PLUS", inteiro("1"), verdadeiro());
        AST.Binaria externa = binaria("PLUS", interna, inteiro("2"));
        ResultadoTipos tipos = verificarExpressao(externa);
        assertEquals(1, tipos.problemas().size());
        assertEquals(TipoSemantico.Basico.ERRO, tipos.tipoDe(externa).get());
    }

    @Test
    public void naoDevePermitirMenosUnarioEmByte() {
        AST.Unaria menos = unaria("MINUS", nome("b"));
        AST.Programa programa = programa(List.of(),
                List.<AST.Declaracao>of(variavel("BYTE_TYPE", "8", "b", inteiro("1"))),
                List.of(), bloco(imprimir(menos)), bloco());
        assertTrue(temErro(verificar(programa), "Operador MINUS incompatível com BYTE<8>"));
    }

    // declaracoes e atribuicoes

    @Test
    public void literalDeveAdotarOTipoDaVariavel() {
        AST.Literal cem = inteiro("100");
        AST.Programa programa = comGlobais(
                List.<AST.Declaracao>of(variavel("BYTE_TYPE", "8", "b", cem)));
        ResultadoTipos tipos = verificar(programa);
        assertTrue(tipos.semErrosNestaEtapa());
        assertEquals(BYTE8, tipos.conversaoDe(cem).get());
    }

    @Test
    public void deveAcusarLiteralForaDaFaixaDaVariavel() {
        AST.Programa programa = comGlobais(
                List.<AST.Declaracao>of(variavel("BYTE_TYPE", "8", "b", inteiro("300"))));
        assertTrue(temErro(verificar(programa), "Literal fora da faixa de BYTE<8>: 300"));
    }

    @Test
    public void deveAceitarLimitesDoInteiroComSinal() {
        AST.Programa ok = comGlobais(List.<AST.Declaracao>of(
                variavel("INT_TYPE", "8", "a", unaria("MINUS", inteiro("128")))));
        assertTrue(verificar(ok).semErrosNestaEtapa());
        AST.Programa fora = comGlobais(List.<AST.Declaracao>of(
                variavel("INT_TYPE", "8", "a", unaria("MINUS", inteiro("129")))));
        assertTrue(temErro(verificar(fora), "Literal fora da faixa de INT<8>: -129"));
    }

    @Test
    public void naoDeveAtribuirInteiroAFloat() {
        AST.Programa programa = comGlobais(List.<AST.Declaracao>of(variavel("FLOAT", null, "f", inteiro("1"))));
        assertTrue(temErro(verificar(programa), "Tipos incompatíveis: esperado FLOAT recebido NUMERAL"));
    }

    @Test
    public void naoDeveAtribuirBoolAInteiro() {
        AST.Programa programa = comSetup(variavel("INT_TYPE", "16", "x", verdadeiro()));
        assertTrue(temErro(verificar(programa), "Tipos incompatíveis: esperado INT<16> recebido BOOL"));
    }

    @Test
    public void naoDeveAtribuirAConstante() {
        AST.Variavel k = constante(tipo("INT_TYPE", "16"), "k", inteiro("1"));
        AST.Programa programa = programa(List.of(), List.<AST.Declaracao>of(k), List.of(),
                bloco(atribuicao("k", inteiro("2"))), bloco());
        assertTrue(temErro(verificar(programa), "Destino não permite escrita: k"));
    }

    @Test
    public void deveAceitarAtribuicaoCompativel() {
        AST.Programa programa = programa(List.of(),
                List.<AST.Declaracao>of(variavel("INT_TYPE", "16", "x", inteiro("1"))), List.of(),
                bloco(atribuicao("x", binaria("MULT", nome("x"), inteiro("2")))), bloco());
        assertTrue(verificar(programa).semErrosNestaEtapa());
    }

    // condicoes e fluxo

    @Test
    public void condicaoDeveSerBool() {
        AST.Programa programa = comSetup(new AST.Se(P, inteiro("1"), bloco(), Optional.empty()));
        assertTrue(temErro(verificar(programa), "Condição deve ser BOOL, mas é NUMERAL"));
    }

    @Test
    public void pareForaDeLacoEErro() {
        AST.Programa programa = comSetup(new AST.Pare(P));
        assertTrue(temErro(verificar(programa), "Pare fora de laço"));
    }

    @Test
    public void pareDentroDeLacoEValido() {
        AST.Programa programa = comSetup(new AST.Enquanto(P, verdadeiro(), bloco(new AST.Pare(P))));
        assertTrue(verificar(programa).semErrosNestaEtapa());
    }

    @Test
    public void deveAcusarCasoDuplicadoNaEscolha() {
        AST.Programa programa = programa(List.of(),
                List.<AST.Declaracao>of(variavel("INT_TYPE", "16", "x", inteiro("1"))), List.of(),
                bloco(new AST.Escolha(P, nome("x"),
                        List.of(new AST.Caso(P, inteiro("1"), bloco()), new AST.Caso(P, inteiro("1"), bloco())),
                        Optional.empty())),
                bloco());
        assertTrue(temErro(verificar(programa), "Caso duplicado: 1"));
    }

    // chamadas e retornos

    private static AST.Funcao dobro() {
        return funcao(tipo("INT_TYPE", "16"), "dobro", List.of(parametro(tipo("INT_TYPE", "16"), "n")),
                bloco(retorno(binaria("MULT", nome("n"), inteiro("2")))));
    }

    @Test
    public void deveAceitarChamadaCorreta() {
        AST.Chamada c = chamada("dobro", inteiro("4"));
        AST.Programa programa = programa(List.of(), List.of(), List.of(dobro()),
                bloco(variavel("INT_TYPE", "16", "r", c)), bloco());
        ResultadoTipos tipos = verificar(programa);
        assertTrue(tipos.semErrosNestaEtapa());
        assertEquals(INT16, tipos.tipoDe(c).get());
    }

    @Test
    public void deveAcusarAridadeErrada() {
        AST.Programa programa = programa(List.of(), List.of(), List.of(dobro()),
                bloco(variavel("INT_TYPE", "16", "r", chamada("dobro", inteiro("1"), inteiro("2")))), bloco());
        assertTrue(temErro(verificar(programa), "Chamada de dobro espera 1 argumento(s), recebeu 2"));
    }

    @Test
    public void deveAcusarArgumentoDeTipoErrado() {
        AST.Programa programa = programa(List.of(), List.of(), List.of(dobro()),
                bloco(variavel("INT_TYPE", "16", "r", chamada("dobro", verdadeiro()))), bloco());
        assertTrue(temErro(verificar(programa), "Tipos incompatíveis: esperado INT<16> recebido BOOL"));
    }

    @Test
    public void procedimentoNaoProduzValor() {
        AST.Funcao p = funcao(tipo("VOID"), "oi", List.of(), bloco());
        AST.Programa programa = programa(List.of(), List.of(), List.of(p),
                bloco(variavel("INT_TYPE", "16", "r", chamada("oi"))), bloco());
        assertTrue(temErro(verificar(programa), "Procedimento oi não produz valor."));
    }

    @Test
    public void procedimentoPodeSerChamadoComoComando() {
        AST.Funcao p = funcao(tipo("VOID"), "oi", List.of(), bloco());
        AST.Programa programa = programa(List.of(), List.of(), List.of(p),
                bloco(new AST.ChamadaComando(P, chamada("oi"))), bloco());
        assertTrue(verificar(programa).semErrosNestaEtapa());
    }

    @Test
    public void procedimentoNaoAdmiteReturnComValor() {
        AST.Funcao p = funcao(tipo("VOID"), "oi", List.of(), bloco(retorno(inteiro("1"))));
        AST.Programa programa = programa(List.of(), List.of(), List.of(p), bloco(), bloco());
        assertTrue(temErro(verificar(programa), "Procedimento oi não admite return com valor"));
    }

    @Test
    public void funcaoDeveRetornarEmTodosOsCaminhos() {
        AST.Funcao f = funcao(tipo("INT_TYPE", "16"), "f", List.of(parametro(tipo("BOOL_TYPE"), "c")),
                bloco(new AST.Se(P, nome("c"), bloco(retorno(inteiro("1"))), Optional.empty())));
        AST.Programa programa = programa(List.of(), List.of(), List.of(f), bloco(), bloco());
        assertTrue(temErro(verificar(programa), "Função f nem sempre retorna valor"));
    }

    @Test
    public void funcaoComIfElseQueRetornaNosDoisLadosEValida() {
        AST.Funcao f = funcao(tipo("INT_TYPE", "16"), "f", List.of(parametro(tipo("BOOL_TYPE"), "c")),
                bloco(new AST.Se(P, nome("c"), bloco(retorno(inteiro("1"))), Optional.of(bloco(retorno(inteiro("2")))))));
        AST.Programa programa = programa(List.of(), List.of(), List.of(f), bloco(), bloco());
        assertTrue(verificar(programa).semErrosNestaEtapa());
    }

    @Test
    public void returnComValorEmSetupEErro() {
        AST.Programa programa = comSetup(retorno(inteiro("1")));
        assertTrue(temErro(verificar(programa), "Setup e loop não admitem return com valor"));
    }

    // vetores

    private static AST.Programa comVetor(AST.Comando... setup) {
        AST.Variavel v = variavel(vetorDe("BYTE_TYPE", "8", "4"), "v", null);
        return programa(List.of(), List.<AST.Declaracao>of(v), List.of(), bloco(setup), bloco());
    }

    @Test
    public void deveTiparAcessoPorIndice() {
        AST.Indice i = new AST.Indice(P, "v", inteiro("3"));
        ResultadoTipos tipos = verificar(comVetor(imprimir(i)));
        assertTrue(tipos.semErrosNestaEtapa());
        assertEquals(BYTE8, tipos.tipoDe(i).get());
        assertFalse(tipos.exigeVerificacaoDeLimites(i));
    }

    @Test
    public void deveAcusarIndiceLiteralForaDoIntervalo() {
        AST.Indice i = new AST.Indice(P, "v", inteiro("4"));
        assertTrue(temErro(verificar(comVetor(imprimir(i))), "Índice 4 fora do intervalo 0 a 3"));
    }

    @Test
    public void deveAcusarIndiceNegativo() {
        AST.Indice i = new AST.Indice(P, "v", unaria("MINUS", inteiro("1")));
        assertTrue(temErro(verificar(comVetor(imprimir(i))), "Índice -1 fora do intervalo 0 a 3"));
    }

    @Test
    public void indiceVariavelFicaParaVerificacaoEmExecucao() {
        AST.Indice i = new AST.Indice(P, "v", nome("k"));
        AST.Programa programa = comVetor(variavel("INT_TYPE", "16", "k", inteiro("1")), imprimir(i));
        ResultadoTipos tipos = verificar(programa);
        assertTrue(tipos.semErrosNestaEtapa());
        assertTrue(tipos.exigeVerificacaoDeLimites(i));
    }

    @Test
    public void indiceDeveSerInteiro() {
        AST.Indice i = new AST.Indice(P, "v", verdadeiro());
        assertTrue(temErro(verificar(comVetor(imprimir(i))), "O índice deve ser inteiro, recebeu BOOL"));
    }

    @Test
    public void indexacaoExigeVetor() {
        AST.Programa programa = programa(List.of(),
                List.<AST.Declaracao>of(variavel("INT_TYPE", "16", "x", inteiro("1"))), List.of(),
                bloco(imprimir(new AST.Indice(P, "x", inteiro("0")))), bloco());
        assertTrue(temErro(verificar(programa), "Indexação exige vetor, recebeu INT<16>"));
    }

    @Test
    public void deveAtribuirAElementoDeVetor() {
        ResultadoTipos tipos = verificar(comVetor(atribuicao("v", inteiro("2"), inteiro("9"))));
        assertTrue(tipos.semErrosNestaEtapa());
    }

    @Test
    public void deveAcusarAtribuicaoDeTipoErradoAElemento() {
        AST.Programa programa = comVetor(atribuicao("v", inteiro("2"), verdadeiro()));
        assertTrue(temErro(verificar(programa), "Tipos incompatíveis: esperado BYTE<8> recebido BOOL"));
    }

    @Test
    public void deveMarcarEscritaDinamicaEmVetor() {
        AST.Atribuicao a = atribuicao("v", nome("k"), inteiro("1"));
        ResultadoTipos tipos = verificar(comVetor(variavel("INT_TYPE", "16", "k", inteiro("0")), a));
        assertTrue(tipos.semErrosNestaEtapa());
        assertTrue(tipos.exigeVerificacaoDeLimites(a));
    }

    @Test
    public void vetorLiteralDeveCasarComOTamanhoEOTipo() {
        AST.Vetor ok = new AST.Vetor(P, List.of(inteiro("1"), inteiro("2"), inteiro("3")));
        AST.Variavel v = variavel(vetorDe("BYTE_TYPE", "8", "3"), "v", ok);
        assertTrue(verificar(programa(List.of(), List.<AST.Declaracao>of(v), List.of(), bloco(), bloco()))
                .semErrosNestaEtapa());

        AST.Vetor curto = new AST.Vetor(P, List.of(inteiro("1"), inteiro("2")));
        AST.Variavel w = variavel(vetorDe("BYTE_TYPE", "8", "3"), "w", curto);
        assertTrue(temErro(verificar(programa(List.of(), List.<AST.Declaracao>of(w), List.of(), bloco(), bloco())),
                "Tamanho de vetor incompatível: esperado 3 recebido 2"));

        AST.Vetor grande = new AST.Vetor(P, List.of(inteiro("1"), inteiro("999"), inteiro("3")));
        AST.Variavel x = variavel(vetorDe("BYTE_TYPE", "8", "3"), "x", grande);
        assertTrue(temErro(verificar(programa(List.of(), List.<AST.Declaracao>of(x), List.of(), bloco(), bloco())),
                "Literal fora da faixa de BYTE<8>: 999"));
    }

    // hardware

    @Test
    public void deveAcusarPinoDuplicado() {
        AST.Programa programa = programa(
                List.of(recurso("OUTPUT", "a", "DIGITAL_PIN", "13"), recurso("INPUT", "b", "DIGITAL_PIN", "13")),
                List.of(), List.of(), bloco(), bloco());
        assertTrue(temErro(verificar(programa), "Pino duplicado: 13"));
    }

    @Test
    public void deveAcusarPinoIncompativelComOModo() {
        AST.Programa programa = programa(List.of(recurso("ANALOG_INPUT", "s", "DIGITAL_PIN", "2")),
                List.of(), List.of(), bloco(), bloco());
        assertTrue(temErro(verificar(programa), "Pino incompatível com o modo: s"));
    }

    @Test
    public void digitalWriteExigeSaida() {
        AST.Programa programa = programa(List.of(recurso("INPUT", "botao", "DIGITAL_PIN", "2")), List.of(),
                List.of(), bloco(acaoComRecurso("DIGITAL_WRITE", alto(), "botao")), bloco());
        assertTrue(temErro(verificar(programa), "Recurso botao é INPUT; a ação exige OUTPUT ou PWM_OUTPUT"));
    }

    @Test
    public void digitalReadEntregaLevel() {
        AST.LeituraPino leitura = new AST.LeituraPino(P, "DIGITAL_READ", "botao");
        AST.Programa programa = programa(List.of(recurso("INPUT_PULLUP", "botao", "DIGITAL_PIN", "2")), List.of(),
                List.of(), bloco(imprimir(leitura)), bloco());
        ResultadoTipos tipos = verificar(programa);
        assertTrue(tipos.semErrosNestaEtapa());
        assertEquals(TipoSemantico.Basico.LEVEL, tipos.tipoDe(leitura).get());
    }

    @Test
    public void analogReadEntregaInteiroDe10Bits() {
        AST.LeituraPino leitura = new AST.LeituraPino(P, "ANALOG_READ", "sensor");
        AST.Programa programa = programa(List.of(recurso("ANALOG_INPUT", "sensor", "ANALOG_PIN", "0")), List.of(),
                List.of(), bloco(imprimir(leitura)), bloco());
        assertEquals(new TipoSemantico.Inteiro(10), verificar(programa).tipoDe(leitura).get());
    }

    @Test
    public void analogReadExigeEntradaAnalogica() {
        AST.LeituraPino leitura = new AST.LeituraPino(P, "ANALOG_READ", "botao");
        AST.Programa programa = programa(List.of(recurso("INPUT", "botao", "DIGITAL_PIN", "2")), List.of(),
                List.of(), bloco(imprimir(leitura)), bloco());
        assertTrue(temErro(verificar(programa), "analogRead exige recurso ANALOG_INPUT: botao"));
    }

    // conversoes

    @Test
    public void conversaoExplicitaDeInteiroParaFloat() {
        AST.Conversao c = new AST.Conversao(P, "FLOAT", Optional.empty(), nome("i"));
        AST.Programa programa = programa(List.of(),
                List.<AST.Declaracao>of(variavel("INT_TYPE", "16", "i", inteiro("1")),
                        variavel("FLOAT", null, "f", c)),
                List.of(), bloco(), bloco());
        ResultadoTipos tipos = verificar(programa);
        assertTrue(tipos.semErrosNestaEtapa());
        assertEquals(TipoSemantico.Basico.FLOAT, tipos.tipoDe(c).get());
    }

    @Test
    public void conversaoParaIntComLargura() {
        AST.Conversao c = new AST.Conversao(P, "INT_TYPE", Optional.of("32"), nome("f"));
        AST.Programa programa = programa(List.of(),
                List.<AST.Declaracao>of(variavel("FLOAT", null, "f", decimal("1.5"))),
                List.of(), bloco(imprimir(c)), bloco());
        assertEquals(new TipoSemantico.Inteiro(32), verificar(programa).tipoDe(c).get());
    }

    // contrato entre as passadas

    @Test
    public void verificadorDeveRecusarResultadoDeNomesComErro() {
        AST.Programa programa = comSetup(imprimir(nome("fantasma")));
        ResultadoNomes nomes = new ResolvedorNomes().analisar(programa);
        assertFalse(nomes.semErrosDeNomes());
        assertThrows(IllegalArgumentException.class, () -> new VerificadorTipos().analisar(programa, nomes));
    }

    @Test
    public void programaCompletoValidoNaoTemErros() {
        AST.Programa programa = programa(
                List.of(recurso("OUTPUT", "led", "DIGITAL_PIN", "13"), recurso("INPUT_PULLUP", "botao", "DIGITAL_PIN", "2")),
                List.<AST.Declaracao>of(variavel("INT_TYPE", "16", "contador", inteiro("0"))),
                List.of(dobro()),
                bloco(new AST.InicioSerial(P, inteiro("9600"))),
                bloco(
                        new AST.Se(P, binaria("EQ", new AST.LeituraPino(P, "DIGITAL_READ", "botao"), new AST.Literal(P, "LOW", "low")),
                                bloco(acaoComRecurso("DIGITAL_WRITE", alto(), "led"),
                                        atribuicao("contador", chamada("dobro", nome("contador")))),
                                Optional.empty()),
                        imprimir(nome("contador"))));
        ResultadoTipos tipos = verificar(programa);
        assertTrue(tipos.semErrosNestaEtapa(), String.valueOf(tipos.problemas()));
    }
}
