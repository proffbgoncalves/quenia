package br.edu.compiladores.quenya.ast;

import br.edu.compiladores.quenya.QuenyaParser;
import br.edu.compiladores.quenya.QuenyaParserBaseVisitor;
import br.edu.compiladores.quenya.ast.AST.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

public class ASTBuilder extends QuenyaParserBaseVisitor<No> {

    private Posicao pos(ParserRuleContext ctx) {
        return new Posicao(ctx.getStart().getLine(), ctx.getStart().getCharPositionInLine());
    }

    // Nome simbolico do token (INT_TYPE, PLUS, DIGITAL_WRITE...)
    private String simbolo(Token token) {
        return QuenyaParser.VOCABULARY.getSymbolicName(token.getType());
    }

    private Expressao expr(ParserRuleContext ctx) {
        return (Expressao) visit(ctx);
    }

    private Optional<Expressao> exprOpcional(ParserRuleContext ctx) {
        return Optional.ofNullable(ctx).map(this::expr);
    }

    private Bloco bloco(QuenyaParser.BlocoContext ctx) {
        return (Bloco) visit(ctx);
    }

    private Tipo tipo(QuenyaParser.TipoContext ctx) {
        return (Tipo) visit(ctx);
    }

    private List<Expressao> argumentos(QuenyaParser.ListaArgumentosContext ctx) {
        List<Expressao> lista = new ArrayList<>();
        if (ctx != null) {
            for (QuenyaParser.ExpressaoContext e : ctx.expressao()) {
                lista.add(expr(e));
            }
        }
        return lista;
    }

    @Override
    public No visitPrograma(QuenyaParser.ProgramaContext ctx) {
        List<Recurso> recursos = new ArrayList<>();
        for (QuenyaParser.DeclaracaoRecursoContext r : ctx.declaracaoRecurso()) {
            recursos.add((Recurso) visit(r));
        }
        List<Declaracao> globais = new ArrayList<>();
        for (QuenyaParser.DeclaracaoGlobalContext g : ctx.declaracaoGlobal()) {
            globais.add((Declaracao) visit(g));
        }
        List<Funcao> funcoes = new ArrayList<>();
        for (QuenyaParser.DeclaracaoFuncaoContext f : ctx.declaracaoFuncao()) {
            funcoes.add((Funcao) visit(f));
        }
        return new Programa(pos(ctx), recursos, globais, funcoes, bloco(ctx.bloco(0)), bloco(ctx.bloco(1)));
    }

    @Override
    public No visitDeclaracaoRecurso(QuenyaParser.DeclaracaoRecursoContext ctx) {
        QuenyaParser.ReferenciaPinoContext pino = ctx.referenciaPino();
        return new Recurso(pos(ctx), simbolo(ctx.tipoRecurso().getStart()), ctx.ID().getText(),
                simbolo(pino.getStart()), pino.INT_LITERAL().getText(), exprOpcional(ctx.expressao()));
    }

    @Override
    public No visitDeclaracaoGlobal(QuenyaParser.DeclaracaoGlobalContext ctx) {
        return new Variavel(pos(ctx), ctx.CONST() != null, tipo(ctx.tipo()), ctx.ID().getText(),
                exprOpcional(ctx.expressao()));
    }

    @Override
    public No visitDeclaracaoLocal(QuenyaParser.DeclaracaoLocalContext ctx) {
        return new Variavel(pos(ctx), ctx.CONST() != null, tipo(ctx.tipo()), ctx.ID().getText(),
                exprOpcional(ctx.expressao()));
    }

    @Override
    public No visitDeclaracaoFuncao(QuenyaParser.DeclaracaoFuncaoContext ctx) {
        QuenyaParser.TipoRetornoContext r = ctx.tipoRetorno();
        Tipo retorno = r.tipo() != null
                ? tipo(r.tipo())
                : new Tipo(pos(r), "VOID", Optional.empty(), Optional.empty());
        List<Parametro> parametros = new ArrayList<>();
        if (ctx.listaParametros() != null) {
            for (QuenyaParser.ParametroContext p : ctx.listaParametros().parametro()) {
                parametros.add((Parametro) visit(p));
            }
        }
        return new Funcao(pos(ctx), retorno, ctx.ID().getText(), parametros, bloco(ctx.bloco()));
    }

    @Override
    public No visitParametro(QuenyaParser.ParametroContext ctx) {
        return new Parametro(pos(ctx), tipo(ctx.tipo()), ctx.ID().getText());
    }

    @Override
    public No visitTipo(QuenyaParser.TipoContext ctx) {
        QuenyaParser.TipoVetorContext vetor = ctx.tipoVetor();
        QuenyaParser.TipoEscalarContext escalar = vetor != null ? vetor.tipoEscalar() : ctx.tipoEscalar();
        Optional<String> largura = Optional.ofNullable(escalar.largura())
                .map(l -> l.INT_LITERAL().getText());
        Optional<String> tamanho = Optional.ofNullable(vetor)
                .map(v -> v.INT_LITERAL().getText());
        return new Tipo(pos(ctx), simbolo(escalar.getStart()), largura, tamanho);
    }

    @Override
    public No visitBloco(QuenyaParser.BlocoContext ctx) {
        List<Comando> comandos = new ArrayList<>();
        for (QuenyaParser.ComandoContext c : ctx.comando()) {
            comandos.add((Comando) visit(c));
        }
        return new Bloco(pos(ctx), comandos);
    }

    @Override
    public No visitComando(QuenyaParser.ComandoContext ctx) {
        if (ctx.declaracaoLocal() != null) return visit(ctx.declaracaoLocal());
        if (ctx.atribuicao() != null) return visit(ctx.atribuicao());
        if (ctx.ACTION() != null) return visit(ctx.corpoAcao());
        if (ctx.SERIAL_BEGIN() != null) return new InicioSerial(pos(ctx), expr(ctx.expressao()));
        if (ctx.IF() != null) {
            Optional<Bloco> senao = ctx.ELSE() != null ? Optional.of(bloco(ctx.bloco(1))) : Optional.empty();
            if (ctx.SERIAL_READ() != null) {
                return new SeLeitura(pos(ctx), ctx.ID().getText(), bloco(ctx.bloco(0)), senao);
            }
            return new Se(pos(ctx), expr(ctx.expressao()), bloco(ctx.bloco(0)), senao);
        }
        if (ctx.SWITCH() != null) {
            List<Caso> casos = new ArrayList<>();
            for (QuenyaParser.CasoSelecaoContext c : ctx.casoSelecao()) {
                casos.add((Caso) visit(c));
            }
            Optional<Bloco> padrao = ctx.ELSE() != null ? Optional.of(bloco(ctx.bloco(0))) : Optional.empty();
            return new Escolha(pos(ctx), expr(ctx.expressao()), casos, padrao);
        }
        
        if (ctx.DO() != null) return new FacaEnquanto(pos(ctx), bloco(ctx.bloco(0)), expr(ctx.expressao()));
        if (ctx.WHILE() != null) return new Enquanto(pos(ctx), expr(ctx.expressao()), bloco(ctx.bloco(0)));
        if (ctx.FOR() != null) {
            Optional<Comando> inicio = Optional.ofNullable(ctx.inicioFor()).map(i -> (Comando) visit(i));
            Optional<Comando> atualizacao = Optional.ofNullable(ctx.atualizacaoFor()).map(a -> (Comando) visit(a));
            return new Para(pos(ctx), inicio, exprOpcional(ctx.expressao()), atualizacao, bloco(ctx.bloco(0)));
        }
        if (ctx.REPEAT() != null) return new Repita(pos(ctx), expr(ctx.expressao()), bloco(ctx.bloco(0)));
        if (ctx.BREAK() != null) return new Pare(pos(ctx));
        if (ctx.CONTINUE() != null) return new Continue(pos(ctx));
        if (ctx.RETURN() != null) return new Retorno(pos(ctx), exprOpcional(ctx.expressao()));
        throw new IllegalStateException("Comando sem no na AST: " + ctx.getText());
    }

    @Override
    public No visitAtribuicao(QuenyaParser.AtribuicaoContext ctx) {
        boolean vetor = ctx.LBRACK() != null;
        Optional<Expressao> indice = vetor ? Optional.of(expr(ctx.expressao(0))) : Optional.empty();
        Expressao valor = expr(ctx.expressao(vetor ? 1 : 0));
        return new Atribuicao(pos(ctx), ctx.ID().getText(), indice, valor);
    }

    @Override
    public No visitCorpoAcao(QuenyaParser.CorpoAcaoContext ctx) {
        if (ctx.LPAREN() != null) {
            Chamada chamada = new Chamada(pos(ctx), ctx.ID().getText(), argumentos(ctx.listaArgumentos()));
            return new ChamadaComando(pos(ctx), chamada);
        }
        Optional<String> recurso = Optional.ofNullable(ctx.ID()).map(TerminalNode::getText);
        return new Acao(pos(ctx), simbolo(ctx.getStart()), List.of(expr(ctx.expressao())), recurso);
    }

    @Override
    public No visitCasoSelecao(QuenyaParser.CasoSelecaoContext ctx) {
        return new Caso(pos(ctx), expr(ctx.expressao()), bloco(ctx.bloco()));
    }

    @Override
    public No visitInicioFor(QuenyaParser.InicioForContext ctx) {
        if (ctx.atribuicao() != null) return visit(ctx.atribuicao());
        if (ctx.corpoAcao() != null) return visit(ctx.corpoAcao());
        return new Variavel(pos(ctx), false, tipo(ctx.tipo()), ctx.ID().getText(),
                Optional.of(expr(ctx.expressao())));
    }

    @Override
    public No visitAtualizacaoFor(QuenyaParser.AtualizacaoForContext ctx) {
        return ctx.atribuicao() != null ? visit(ctx.atribuicao()) : visit(ctx.corpoAcao());
    }

    @Override
    public No visitExpressao(QuenyaParser.ExpressaoContext ctx) {
        return visit(ctx.expressaoOu());
    }

    
    private Expressao encadear(ParserRuleContext ctx, List<? extends ParserRuleContext> operandos) {
        Expressao acumulada = expr(operandos.get(0));
        for (int i = 1; i < operandos.size(); i++) {
            ParseTree filho = ctx.getChild(2 * i - 1);
            
            String operador = filho instanceof TerminalNode terminal
                    ? simbolo(terminal.getSymbol())
                    : simbolo(((ParserRuleContext) filho).getStart());
            acumulada = new Binaria(acumulada.pos(), operador, acumulada, expr(operandos.get(i)));
        }
        return acumulada;
    }

    @Override
    public No visitExpressaoOu(QuenyaParser.ExpressaoOuContext ctx) {
        return encadear(ctx, ctx.expressaoE());
    }

    @Override
    public No visitExpressaoE(QuenyaParser.ExpressaoEContext ctx) {
        return encadear(ctx, ctx.expressaoRelacional());
    }

    @Override
    public No visitExpressaoRelacional(QuenyaParser.ExpressaoRelacionalContext ctx) {
        return encadear(ctx, ctx.expressaoAditiva());
    }

    @Override
    public No visitExpressaoAditiva(QuenyaParser.ExpressaoAditivaContext ctx) {
        return encadear(ctx, ctx.expressaoMultiplicativa());
    }

    @Override
    public No visitExpressaoMultiplicativa(QuenyaParser.ExpressaoMultiplicativaContext ctx) {
        return encadear(ctx, ctx.expressaoUnaria());
    }

    @Override
    public No visitExpressaoUnaria(QuenyaParser.ExpressaoUnariaContext ctx) {
        if (ctx.expressaoPrimaria() != null) return visit(ctx.expressaoPrimaria());
        return new Unaria(pos(ctx), simbolo(ctx.getStart()), expr(ctx.expressaoUnaria()));
    }

    @Override
    public No visitExpressaoPrimaria(QuenyaParser.ExpressaoPrimariaContext ctx) {
        String inicio = ctx.getStart().getText();     // texto real: nome de variavel/funcao
        String token = simbolo(ctx.getStart());       // nome simbolico: operacao/tipo
        Optional<String> largura = Optional.ofNullable(ctx.largura()).map(l -> l.INT_LITERAL().getText());

        if (ctx.DIGITAL_READ() != null || ctx.ANALOG_READ() != null) {
            return new LeituraPino(pos(ctx), token, ctx.ID().getText());
        }
        if (ctx.TIME_TYPE() != null) {
            return new Tempo(pos(ctx), ctx.INT_LITERAL(0).getText(), ctx.INT_LITERAL(1).getText());
        }
        if (ctx.INT_TYPE() != null || ctx.BYTE_TYPE() != null || ctx.FLOAT() != null) {
            return new Conversao(pos(ctx), token, largura, expr(ctx.expressao(0)));
        }
        if (ctx.BIT_NOT() != null || ctx.BIT_AND() != null || ctx.BIT_OR() != null
                || ctx.BIT_XOR() != null || ctx.SHIFT_LEFT() != null || ctx.SHIFT_RIGHT() != null) {
            List<Expressao> operandos = new ArrayList<>();
            for (QuenyaParser.ExpressaoContext e : ctx.expressao()) {
                operandos.add(expr(e));
            }
            return new OperacaoBit(pos(ctx), token, largura.orElseThrow(), operandos);
        }
        if (ctx.ID() != null) {
            if (ctx.LPAREN() != null) return new Chamada(pos(ctx), inicio, argumentos(ctx.listaArgumentos()));
            if (ctx.LBRACK() != null) return new Indice(pos(ctx), inicio, expr(ctx.expressao(0)));
            return new Nome(pos(ctx), inicio);
        }
        if (ctx.LPAREN() != null) return visit(ctx.expressao(0));
        if (ctx.LBRACK() != null) return new Vetor(pos(ctx), argumentos(ctx.listaArgumentos()));

        return new Literal(pos(ctx), token, ctx.getText());
    }
}
