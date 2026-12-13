import java.util.*;

public class RiscVGenerator extends CMinusBaseVisitor<Void> {

    private int tempBaseOffset = 0;
    private int tempDepth = 0;

    private final SemanticAnalyzer analyzer;
    private final StringBuilder dataSection = new StringBuilder();
    private final StringBuilder textSection = new StringBuilder();
    private final List<String> globalVars = new ArrayList<>();
    private final Map<String, Integer> mainLocalOffsets = new LinkedHashMap<>();

    private int labelCounter = 0;
    private int mainFrameSize = 0;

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
        globalVars.clear();
        mainLocalOffsets.clear();
        labelCounter = 0;
        tempDepth = 0;

        dataSection.append(".data\n");
        for (SymbolTable.SymbolEntry entry : analyzer.getSymbolTable().getGlobalScope().symbols.values()) {
            if (!entry.predefined && entry.kind == SymbolTable.Kind.VAR) {
                globalVars.add(entry.name);
                dataSection.append(entry.name).append(": .word 0\n");
            }
        }

        int offsetAcc = 0;
        for (CMinusParser.DeclarationContext d : tree.declaration()) {
            if (d.funDeclaration() != null && "main".equals(d.funDeclaration().ID().getText())) {
                offsetAcc = collectLocals(d.funDeclaration().compoundStmt(), offsetAcc);
            }
        }

        tempBaseOffset = offsetAcc;
        int maxTempBytes = 128; // hasta 32 temporales anidados
        int rawFrame = tempBaseOffset + maxTempBytes + 16;
        mainFrameSize = ((rawFrame + 15) / 16) * 16;

        textSection.append(".text\n");
        emit("call main");
        emit("li a7, 10");
        emit("ecall");
        emit("");

        for (CMinusParser.DeclarationContext d : tree.declaration()) {
            if (d.funDeclaration() != null && "main".equals(d.funDeclaration().ID().getText())) {
                emitMain(d.funDeclaration());
            }
        }

        return dataSection.toString() + "\n" + textSection.toString();
    }

    private void pushTempA0() {
    int off = tempBaseOffset + (tempDepth * 4);
    emit("sw a0, " + off + "(sp)");
    tempDepth++;
}

    private void popTempToT0() {
        tempDepth--;
        int off = tempBaseOffset + (tempDepth * 4);
        emit("lw t0, " + off + "(sp)");
    }

    private int collectLocals(CMinusParser.CompoundStmtContext block, int currentOff) {
        for (CMinusParser.VarDeclarationContext vd : block.localDeclarations().varDeclaration()) {
            if (vd.NUM() == null) {
                mainLocalOffsets.put(vd.ID().getText(), currentOff);
                currentOff += 4;
            }
        }
        for (CMinusParser.StatementContext st : block.statementList().statement()) {
            if (st.compoundStmt() != null) {
                currentOff = collectLocals(st.compoundStmt(), currentOff);
            } else if (st.selectionStmt() != null) {
                for (CMinusParser.StatementContext sub : st.selectionStmt().statement()) {
                    if (sub.compoundStmt() != null) {
                        currentOff = collectLocals(sub.compoundStmt(), currentOff);
                    }
                }
            } else if (st.iterationStmt() != null && st.iterationStmt().statement().compoundStmt() != null) {
                currentOff = collectLocals(st.iterationStmt().statement().compoundStmt(), currentOff);
            }
        }
        return currentOff;
    }

    private void emitMain(CMinusParser.FunDeclarationContext fnCtx) {
        int raOffset = mainFrameSize - 4;
        emit("main:");
        emit("addi sp, sp, -" + mainFrameSize);
        emit("sw ra, " + raOffset + "(sp)");

        CMinusParser.CompoundStmtContext body = fnCtx.compoundStmt();
        for (CMinusParser.StatementContext st : body.statementList().statement()) {
            visit(st);
        }

        String endLabel = newLabel("main_end");
        emit(endLabel + ":");
        emit("lw ra, " + raOffset + "(sp)");
        emit("addi sp, sp, " + mainFrameSize);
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
        int raOffset = mainFrameSize - 4;
        if (ctx.expression() != null) {
            visit(ctx.expression());
        }
        emit("lw ra, " + raOffset + "(sp)");
        emit("addi sp, sp, " + mainFrameSize);
        emit("ret");
        return null;
    }

    @Override
    public Void visitExpression(CMinusParser.ExpressionContext ctx) {
        if (ctx.var() != null && ctx.expression() != null) {
            // Evalua el lado derecho primero (asociatividad a derecha: a = b = 7)
            visit(ctx.expression());
            emitStoreVar(ctx.var().ID().getText());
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
            emitLoadVar(ctx.var().ID().getText());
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
        if ("output".equals(fnName) && ctx.args() != null && !ctx.args().expression().isEmpty()) {
            visit(ctx.args().expression(0)); // valor a imprimir en a0
            emit("li a7, 1");
            emit("ecall");
            emit("li a0, 10");
            emit("li a7, 11");
            emit("ecall");
        }
        return null;
    }

    private void emitLoadVar(String name) {
        if (mainLocalOffsets.containsKey(name)) {
            int off = mainLocalOffsets.get(name);
            emit("lw a0, " + off + "(sp)");
        } else {
            emit("la t0, " + name);
            emit("lw a0, 0(t0)");
        }
    }

    private void emitStoreVar(String name) {
        if (mainLocalOffsets.containsKey(name)) {
            int off = mainLocalOffsets.get(name);
            emit("sw a0, " + off + "(sp)");
        } else {
            emit("la t0, " + name);
            emit("sw a0, 0(t0)");
        }
    }
}