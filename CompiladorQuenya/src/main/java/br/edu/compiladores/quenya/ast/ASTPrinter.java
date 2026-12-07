package br.edu.compiladores.quenya.ast;

import java.lang.reflect.RecordComponent;
import java.util.List;
import java.util.Optional;

public class ASTPrinter {

    public static void imprimir(AST.No no) {
        imprimir(no, "", "");
    }

    private static void imprimir(Object valor, String rotulo, String recuo) {
        if (valor instanceof Optional) {
            ((Optional<?>) valor).ifPresent(v -> imprimir(v, rotulo, recuo));
        } else if (valor instanceof List) {
            for (Object item : (List<?>) valor) {
                imprimir(item, rotulo, recuo);
            }
        } else if (valor instanceof AST.No) {
            AST.No no = (AST.No) valor;
            System.out.printf("%s%s%s @%d:%d%n", recuo, rotulo, no.getClass().getSimpleName(),
                    no.pos().linha(), no.pos().coluna());
            for (RecordComponent campo : no.getClass().getRecordComponents()) {
                if (!campo.getName().equals("pos")) {
                    imprimir(ler(campo, no), campo.getName() + ": ", recuo + "  ");
                }
            }
        } else {
            System.out.println(recuo + rotulo + valor);
        }
    }

    private static Object ler(RecordComponent campo, Object alvo) {
        try {
            return campo.getAccessor().invoke(alvo);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
