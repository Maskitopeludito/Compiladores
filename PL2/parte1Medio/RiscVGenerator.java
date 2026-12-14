import java.util.*;

public class RiscVGenerator extends CMinusBaseVisitor<Void> {

    private final SemanticAnalyzer analyzer;
    private final StringBuilder dataSection = new StringBuilder();
    private final StringBuilder textSection = new StringBuilder();

    private int labelCounter = 0;
    private String currentFunctionEndLabel = null;
    private boolean usedArrayIndexCheck = false;

    public RiscVGenerator(SemanticAnalyzer analyzer) {
        this.analyzer = analyzer;
    }

    private String newLabel(String prefix) {
        return prefix + "_" + (labelCounter++);
    }

    private void emit(String instr) {
        textSection.append(instr).append("\n");
    }

    public String generate(CMinusParser.ProgramContext tree) {
        dataSection.setLength(0);
        textSection.setLength(0);
        labelCounter = 0;
        currentFunctionEndLabel = null;
        usedArrayIndexCheck = false;

        // 1. Segmento .data: variables y arrays globales
        dataSection.append(".data\n");
        for (SymbolTable.SymbolEntry entry : analyzer.getSymbolTable().getGlobalScope().symbols.values()) {
            if (entry.predefined) continue;
            if (entry.kind == SymbolTable.Kind.VAR) {
                dataSection.append(entry.name).append(": .word 0\n");
            } else if (entry.kind == SymbolTable.Kind.ARRAY) {
                dataSection.append(entry.name).append(": .zero ").append(entry.arraySize * 4).append("\n");
            }
        }

        // 2. Arranque en .text (Ripes inicia en la primera instruccion)
        textSection.append(".text\n");
        emit("call main");
        emit("li a7, 10");
        emit("ecall");
        emit("");

        // 3. Codigo de todas las funciones declaradas
        for (CMinusParser.DeclarationContext d : tree.declaration()) {
            if (d.funDeclaration() != null) {
                emitFunction(d.funDeclaration());
                emit("");
            }
        }

        // 4. Rutina de error para indice de array negativo (ecall 93, codigo 1)
        if (usedArrayIndexCheck) {
            emit("_error_indice_negativo:");
            emit("li a0, 1");
            emit("li a7, 93");
            emit("ecall");
        }

        return dataSection.toString() + "\n" + textSection.toString();
    }

    private void pushTempA0() {
        emit("addi sp, sp, -4");
        emit("sw a0, 0(sp)");
    }

    private void popTempToT0() {
        emit("lw t0, 0(sp)");
        emit("addi sp, sp, 4");
    }

    private void popTempToA0() {
        emit("lw a0, 0(sp)");
        emit("addi sp, sp, 4");
    }

    private void emitFunction(CMinusParser.FunDeclarationContext fnCtx) {
        SymbolTable.SymbolEntry fnEntry = analyzer.getFunBinding(fnCtx);
        String fnName = fnEntry.name;
        int frameSize = fnEntry.frameSize;
        currentFunctionEndLabel = newLabel(fnName + "_end");

        // Prologo: reservar marco, guardar ra y s0, fijar s0 al sp de entrada
        emit(fnName + ":");
        emit("addi sp, sp, -" + frameSize);
        emit("sw ra, " + (frameSize - 4) + "(sp)");
        emit("sw s0, " + (frameSize - 8) + "(sp)");
        emit("addi s0, sp, " + frameSize);

        // Copiar parametros a sus ranuras del marco (sobreviven a llamadas/recursion)
        for (int i = 0; i < fnEntry.paramEntries.size(); i++) {
            SymbolTable.SymbolEntry pEntry = fnEntry.paramEntries.get(i);
            if (i < 8) {
                emit("sw a" + i + ", " + pEntry.stackOffset + "(s0)");
            } else {
                int callerOff = (i - 8) * 4;
                emit("lw t0, " + callerOff + "(s0)");
                emit("sw t0, " + pEntry.stackOffset + "(s0)");
            }
        }

        // Cuerpo de la funcion
        CMinusParser.CompoundStmtContext body = fnCtx.compoundStmt();
        for (CMinusParser.StatementContext st : body.statementList().statement()) {
            visit(st);
        }

        // Epilogo unico: restaura ra, s0 y sp manteniendo el valor de retorno en a0
        emit(currentFunctionEndLabel + ":");
        emit("lw ra, -4(s0)");
        emit("mv t0, s0");
        emit("lw s0, -8(s0)");
        emit("mv sp, t0");
        emit("ret");
    }

    @Override
    public Void visitCompoundStmt(CMinusParser.CompoundStmtContext ctx) {
        for (CMinusParser.StatementContext st : ctx.statementList().statement()) {
            visit(st);
        }
        return null;
    }

    @Override
    public Void visitExpressionStmt(CMinusParser.ExpressionStmtContext ctx) {
        if (ctx.expression() != null) {
            visit(ctx.expression());
        }
        return null;
    }

    @Override
    public Void visitSelectionStmt(CMinusParser.SelectionStmtContext ctx) {
        String elseLabel = newLabel("else");
        String endLabel = newLabel("endif");

        visit(ctx.expression()); // resultado en a0
        emit("beqz a0, " + elseLabel);

        visit(ctx.statement(0));
        if (ctx.statement().size() > 1) {
            emit("j " + endLabel);
            emit(elseLabel + ":");
            visit(ctx.statement(1));
            emit(endLabel + ":");
        } else {
            emit(elseLabel + ":");
        }
        return null;
    }

    @Override
    public Void visitIterationStmt(CMinusParser.IterationStmtContext ctx) {
        if (ctx.WHILE() != null) {
            String startLabel = newLabel("while_start");
            String endLabel = newLabel("while_end");

            emit(startLabel + ":");
            visit(ctx.expression()); // condicion en a0
            emit("beqz a0, " + endLabel);

            visit(ctx.statement());
            emit("j " + startLabel);
            emit(endLabel + ":");
        }
        return null;
    }

    @Override
    public Void visitReturnStmt(CMinusParser.ReturnStmtContext ctx) {
        if (ctx.expression() != null) {
            visit(ctx.expression()); // valor de retorno en a0
        }
        emit("j " + currentFunctionEndLabel);
        return null;
    }

    @Override
    public Void visitExpression(CMinusParser.ExpressionContext ctx) {
        if (ctx.var() != null && ctx.expression() != null) {
            // Evaluar primero el lado derecho (asociatividad a derecha: a = b = 7)
            visit(ctx.expression());
            SymbolTable.SymbolEntry entry = analyzer.getVarBinding(ctx.var());

            if (ctx.var().expression() != null) {
                // Asignacion a elemento de array: a[idx] = expr
                pushTempA0();
                emitElementAddressToT0(ctx.var());
                popTempToA0();
                emit("sw a0, 0(t0)");
            } else {
                emitStoreScalar(entry);
            }
            return null;
        }
        return visit(ctx.logicalOrExpression());
    }

    @Override
    public Void visitSimpleExpression(CMinusParser.SimpleExpressionContext ctx) {
        visit(ctx.additiveExpression(0));
        if (ctx.relop() != null) {
            pushTempA0();
            visit(ctx.additiveExpression(1));
            emit("mv t1, a0");
            popTempToT0();

            String op = ctx.relop().getText();
            switch (op) {
                case "<"  -> emit("slt a0, t0, t1");
                case ">"  -> emit("slt a0, t1, t0");
                case "<=" -> { emit("slt a0, t1, t0"); emit("xori a0, a0, 1"); }
                case ">=" -> { emit("slt a0, t0, t1"); emit("xori a0, a0, 1"); }
                case "==" -> { emit("sub a0, t0, t1"); emit("seqz a0, a0"); }
                case "!=" -> { emit("sub a0, t0, t1"); emit("snez a0, a0"); }
                default   -> emit("li a0, 0");
            }
        }
        return null;
    }

    @Override
    public Void visitAdditiveExpression(CMinusParser.AdditiveExpressionContext ctx) {
        visit(ctx.term(0));
        for (int i = 1; i < ctx.term().size(); i++) {
            pushTempA0();
            visit(ctx.term(i));
            emit("mv t1, a0");
            popTempToT0();

            String op = ctx.getChild(2 * i - 1).getText();
            if ("+".equals(op)) {
                emit("add a0, t0, t1");
            } else {
                emit("sub a0, t0, t1");
            }
        }
        return null;
    }

    @Override
    public Void visitTerm(CMinusParser.TermContext ctx) {
        visit(ctx.unaryExpression(0));
        for (int i = 1; i < ctx.unaryExpression().size(); i++) {
            pushTempA0();
            visit(ctx.unaryExpression(i));
            emit("mv t1, a0");
            popTempToT0();

            String op = ctx.getChild(2 * i - 1).getText();
            if ("*".equals(op)) {
                emit("mul a0, t0, t1");
            } else if ("/".equals(op)) {
                emit("div a0, t0, t1");
            }
        }
        return null;
    }

    @Override
    public Void visitUnaryExpression(CMinusParser.UnaryExpressionContext ctx) {
        if (ctx.unaryExpression() != null) {
            visit(ctx.unaryExpression());
            String op = ctx.getChild(0).getText();
            if ("-".equals(op)) {
                emit("neg a0, a0");
            } else if ("!".equals(op)) {
                emit("seqz a0, a0");
            }
            return null;
        }
        return visit(ctx.factor());
    }

    @Override
    public Void visitFactor(CMinusParser.FactorContext ctx) {
        if (ctx.NUM() != null) {
            emit("li a0, " + ctx.NUM().getText());
            return null;
        }
        if (ctx.TRUE() != null) {
            emit("li a0, 1");
            return null;
        }
        if (ctx.FALSE() != null) {
            emit("li a0, 0");
            return null;
        }
        if (ctx.expression() != null) {
            return visit(ctx.expression());
        }
        if (ctx.var() != null) {
            SymbolTable.SymbolEntry entry = analyzer.getVarBinding(ctx.var());
            if (ctx.var().expression() != null) {
                emitElementAddressToT0(ctx.var());
                emit("lw a0, 0(t0)");
            } else if (entry.isArray) {
                emitArrayBaseToA0(entry);
            } else {
                emitLoadScalar(entry);
            }
            return null;
        }
        if (ctx.call() != null) {
            return visit(ctx.call());
        }
        return null;
    }

    @Override
    public Void visitCall(CMinusParser.CallContext ctx) {
        String fnName = ctx.ID().getText();
        List<CMinusParser.ExpressionContext> argExprs =
                ctx.args() != null ? ctx.args().expression() : Collections.emptyList();

        // Funcion predefinida output(x)
        if ("output".equals(fnName) && !argExprs.isEmpty()) {
            visit(argExprs.get(0));
            emit("li a7, 1");
            emit("ecall");
            emit("li a0, 10");
            emit("li a7, 11");
            emit("ecall");
            return null;
        }

        SymbolTable.SymbolEntry fnEntry = analyzer.getCallBinding(ctx);
        int numArgs = argExprs.size();

        // 1. Evaluar argumentos de izquierda a derecha y guardarlos en pila
        for (int i = 0; i < numArgs; i++) {
            CMinusParser.ExpressionContext argCtx = argExprs.get(i);
            boolean expectsArray = (fnEntry != null && i < fnEntry.params.size() && fnEntry.params.get(i).isArray);
            if (expectsArray) {
                CMinusParser.VarContext plainVar = analyzer.extractPlainVar(argCtx);
                SymbolTable.SymbolEntry arrEntry = analyzer.getVarBinding(plainVar);
                emitArrayBaseToA0(arrEntry);
            } else {
                visit(argCtx);
            }
            pushTempA0();
        }

        // 2. Pasar argumentos segun convenio RISC-V (a0-a7 y pila si > 8)
        if (numArgs <= 8) {
            for (int k = 0; k < numArgs; k++) {
                int off = (numArgs - 1 - k) * 4;
                emit("lw a" + k + ", " + off + "(sp)");
            }
            if (numArgs > 0) {
                emit("addi sp, sp, " + (numArgs * 4));
            }
            emit("call " + fnName);
        } else {
            int extra = numArgs - 8;
            for (int k = 0; k < 8; k++) {
                int off = (numArgs - 1 - k) * 4;
                emit("lw a" + k + ", " + off + "(sp)");
            }
            emit("addi sp, sp, -" + (extra * 4));
            for (int j = 0; j < extra; j++) {
                int srcOff = (extra + (extra - 1 - j)) * 4;
                emit("lw t0, " + srcOff + "(sp)");
                emit("sw t0, " + (j * 4) + "(sp)");
            }
            emit("call " + fnName);
            emit("addi sp, sp, " + ((numArgs + extra) * 4));
        }
        return null;
    }

    // ==================== AUXILIARES DE VARIABLES Y ARRAYS ====================

    private void emitLoadScalar(SymbolTable.SymbolEntry entry) {
        if (entry.isGlobal) {
            emit("la t0, " + entry.name);
            emit("lw a0, 0(t0)");
        } else {
            emit("lw a0, " + entry.stackOffset + "(s0)");
        }
    }

    private void emitStoreScalar(SymbolTable.SymbolEntry entry) {
        if (entry.isGlobal) {
            emit("la t0, " + entry.name);
            emit("sw a0, 0(t0)");
        } else {
            emit("sw a0, " + entry.stackOffset + "(s0)");
        }
    }

    private void emitArrayBaseToA0(SymbolTable.SymbolEntry entry) {
        if (entry.isGlobal) {
            emit("la a0, " + entry.name);
        } else if (entry.kind == SymbolTable.Kind.PARAM) {
            emit("lw a0, " + entry.stackOffset + "(s0)");
        } else {
            emit("addi a0, s0, " + entry.stackOffset);
        }
    }

    private void emitArrayBaseToT0(SymbolTable.SymbolEntry entry) {
        if (entry.isGlobal) {
            emit("la t0, " + entry.name);
        } else if (entry.kind == SymbolTable.Kind.PARAM) {
            emit("lw t0, " + entry.stackOffset + "(s0)");
        } else {
            emit("addi t0, s0, " + entry.stackOffset);
        }
    }

    private void emitElementAddressToT0(CMinusParser.VarContext varCtx) {
        SymbolTable.SymbolEntry entry = analyzer.getVarBinding(varCtx);
        usedArrayIndexCheck = true;

        // Evaluar indice en a0 y comprobar que no sea negativo
        visit(varCtx.expression());
        emit("blt a0, zero, _error_indice_negativo");
        emit("slli t1, a0, 2");

        // Direccion base en t0 + desplazamiento i * 4
        emitArrayBaseToT0(entry);
        emit("add t0, t0, t1");
    }
}