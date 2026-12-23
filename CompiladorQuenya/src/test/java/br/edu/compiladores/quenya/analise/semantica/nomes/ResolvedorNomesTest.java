package br.edu.compiladores.quenya.analise.semantica.nomes;

import static br.edu.compiladores.quenya.analise.semantica.Arvores.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.compiladores.quenya.analise.semantica.simbolo.Simbolo;
import br.edu.compiladores.quenya.analise.semantica.tipo.TipoSemantico;
import br.edu.compiladores.quenya.ast.AST;
import java.util.List;
import org.junit.jupiter.api.Test;

public class ResolvedorNomesTest {

    private static boolean temErro(ResultadoNomes resultado, String trecho) {
        return resultado.problemas().stream().anyMatch(p -> p.mensagem().contains(trecho));
    }

    @Test
    public void deveCriarSimboloParaGlobalEVincularODeclarado() {
        AST.Variavel x = variavel("INT_TYPE", "16", "x", inteiro("1"));
        AST.Programa programa = programa(List.of(), List.<AST.Declaracao>of(x), List.of(), bloco(), bloco());

        ResultadoNomes nomes = new ResolvedorNomes().analisar(programa);

        assertTrue(nomes.semErrosDeNomes());
        Simbolo simbolo = nomes.simboloDe(x).get();
        assertEquals(Simbolo.Categoria.VARIAVEL, simbolo.categoria());
        assertEquals(new TipoSemantico.Inteiro(16), simbolo.tipo());
    }

    @Test
    public void deveVincularOUsoDeUmNomeAoSimboloDaDeclaracao() {
        AST.Variavel x = variavel("INT_TYPE", "16", "x", inteiro("1"));
        AST.Nome uso = nome("x");
        AST.Programa programa = programa(List.of(), List.<AST.Declaracao>of(x), List.of(),
                bloco(imprimir(uso)), bloco());

        ResultadoNomes nomes = new ResolvedorNomes().analisar(programa);

        assertTrue(nomes.semErrosDeNomes());
        assertEquals(nomes.simboloDe(x).get(), nomes.simboloDe(uso).get());
    }

    @Test
    public void deveAcusarDeclaracaoGlobalDuplicada() {
        AST.Programa programa = programa(List.of(),
                List.<AST.Declaracao>of(variavel("BOOL_TYPE", null, "a", verdadeiro()),
                        variavel("BOOL_TYPE", null, "a", verdadeiro())),
                List.of(), bloco(), bloco());

        ResultadoNomes nomes = new ResolvedorNomes().analisar(programa);

        assertTrue(temErro(nomes, "Declaração global duplicada: a"));
    }

    @Test
    public void deveAcusarNomeNaoDeclarado() {
        ResultadoNomes nomes = new ResolvedorNomes().analisar(comSetup(imprimir(nome("fantasma"))));

        assertTrue(temErro(nomes, "Não foi declarado: fantasma"));
    }

    @Test
    public void deveAcusarTipoDesconhecido() {
        AST.Programa programa = programa(List.of(),
                List.<AST.Declaracao>of(variavel("INVENTADO", null, "a", null)),
                List.of(), bloco(), bloco());

        assertTrue(temErro(new ResolvedorNomes().analisar(programa), "Tipo desconhecido: INVENTADO"));
    }

    @Test
    public void deveProibirSombreamentoDeGlobalEmLocal() {
        AST.Programa programa = programa(List.of(),
                List.<AST.Declaracao>of(variavel("INT_TYPE", "16", "x", inteiro("1"))),
                List.of(), bloco(variavel("INT_TYPE", "16", "x", inteiro("2"))), bloco());

        assertTrue(temErro(new ResolvedorNomes().analisar(programa), "Sombreamento proibido: x"));
    }

    @Test
    public void deveProibirSombreamentoEmBlocoInterno() {
        AST.Programa programa = comSetup(
                variavel("INT_TYPE", "16", "y", inteiro("1")),
                bloco(variavel("INT_TYPE", "16", "y", inteiro("2"))));

        assertTrue(temErro(new ResolvedorNomes().analisar(programa), "Sombreamento proibido: y"));
    }

    @Test
    public void deveLiberarONomeDepoisQueOBlocoTermina() {
        AST.Programa programa = comSetup(
                bloco(variavel("INT_TYPE", "16", "z", inteiro("1"))),
                variavel("INT_TYPE", "16", "z", inteiro("2")));

        assertTrue(new ResolvedorNomes().analisar(programa).semErrosDeNomes());
    }

    @Test
    public void deveEnxergarLocalSoDepoisDoInicializador() {
        AST.Programa programa = comSetup(variavel("INT_TYPE", "16", "x", nome("x")));

        assertTrue(temErro(new ResolvedorNomes().analisar(programa), "Não foi declarado: x"));
    }

    @Test
    public void deveAcusarParametroDuplicado() {
        AST.Funcao f = funcao(tipo("VOID"), "f",
                List.of(parametro(tipo("BOOL_TYPE"), "p"), parametro(tipo("BOOL_TYPE"), "p")), bloco());
        AST.Programa programa = programa(List.of(), List.of(), List.of(f), bloco(), bloco());

        assertTrue(temErro(new ResolvedorNomes().analisar(programa), "Parâmetro duplicado: p"));
    }

    @Test
    public void deveProibirChamadaEmInicializadorGlobal() {
        AST.Funcao f = funcao(tipo("INT_TYPE", "16"), "dobro", List.of(), bloco(retorno(inteiro("2"))));
        AST.Variavel g = variavel("INT_TYPE", "16", "g", chamada("dobro"));
        AST.Programa programa = programa(List.of(), List.<AST.Declaracao>of(g), List.of(f), bloco(), bloco());

        assertTrue(temErro(new ResolvedorNomes().analisar(programa),
                "Chamada proibida em inicializador global: dobro"));
    }

    @Test
    public void inicializadorGlobalSoEnxergaOQueFoiDeclaradoAntes() {
        AST.Programa programa = programa(List.of(),
                List.<AST.Declaracao>of(variavel("INT_TYPE", "16", "a", nome("b")),
                        variavel("INT_TYPE", "16", "b", inteiro("1"))),
                List.of(), bloco(), bloco());

        assertTrue(temErro(new ResolvedorNomes().analisar(programa), "Não foi declarado: b"));
    }

    @Test
    public void deveAcusarRecursoUsadoComoValor() {
        AST.Programa programa = programa(List.of(recurso("OUTPUT", "led", "DIGITAL_PIN", "13")),
                List.of(), List.of(), bloco(imprimir(nome("led"))), bloco());

        assertTrue(temErro(new ResolvedorNomes().analisar(programa), "Categoria inadequada para valor: led"));
    }

    @Test
    public void deveAcusarAcaoSobreNomeQueNaoERecurso() {
        AST.Programa programa = programa(List.of(),
                List.<AST.Declaracao>of(variavel("INT_TYPE", "16", "x", inteiro("1"))), List.of(),
                bloco(acaoComRecurso("DIGITAL_WRITE", alto(), "x")), bloco());

        assertTrue(temErro(new ResolvedorNomes().analisar(programa), "Categoria inadequada para recurso: x"));
    }

    @Test
    public void deveAcusarChamadaDeAlgoQueNaoERotina() {
        AST.Programa programa = programa(List.of(),
                List.<AST.Declaracao>of(variavel("INT_TYPE", "16", "x", inteiro("1"))), List.of(),
                bloco(new AST.ChamadaComando(P, chamada("x"))), bloco());

        assertTrue(temErro(new ResolvedorNomes().analisar(programa), "Categoria inadequada para chamada: x"));
    }

    @Test
    public void rotinaEnxergaGlobaisEParametros() {
        AST.Variavel g = variavel("INT_TYPE", "16", "g", inteiro("1"));
        AST.Funcao f = funcao(tipo("INT_TYPE", "16"), "soma",
                List.of(parametro(tipo("INT_TYPE", "16"), "p")),
                bloco(retorno(binaria("PLUS", nome("g"), nome("p")))));
        AST.Programa programa = programa(List.of(), List.<AST.Declaracao>of(g), List.of(f), bloco(), bloco());

        assertTrue(new ResolvedorNomes().analisar(programa).semErrosDeNomes());
    }
}
