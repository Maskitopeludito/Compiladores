import java.util.*;
import org.antlr.v4.runtime.RuleContext;
import org.antlr.v4.runtime.tree.ParseTree;

public class SemanticAnalyzer extends CMinusBaseVisitor<SymbolTable.Type> {

    private final SymbolTable symbolTable = new SymbolTable();
    private final List<String> errors = new ArrayList<>();
    private final Map<ParseTree, SymbolTable.Type> exprTypes = new IdentityHashMap<>();
    private final Map<CMinusParser.VarContext, SymbolTable.SymbolEntry> varBindings = new IdentityHashMap<>();
    private final Map<CMinusParser.VarDeclarationContext, SymbolTable.SymbolEntry> declBindings = new IdentityHashMap<>();
    private final Map<CMinusParser.FunDeclarationContext, SymbolTable.SymbolEntry> funBindings = new IdentityHashMap<>();
    private final Map<CMinusParser.CallContext, SymbolTable.SymbolEntry> callBindings = new IdentityHashMap<>();

    private SymbolTable.Type currentFunctionReturnType = null;
    private String currentFunctionName = null;
    private int nextLocalOffset = 0;

    public List<String> getErrors() {
        return errors;
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public SymbolTable getSymbolTable() {
        return symbolTable;
    }

    public SymbolTable.Type getExprType(ParseTree node) {
        return exprTypes.getOrDefault(node, SymbolTable.Type.ERROR);
    }

    public SymbolTable.SymbolEntry getVarBinding(CMinusParser.VarContext ctx) {
        return varBindings.get(ctx);
    }

    public SymbolTable.SymbolEntry getDeclBinding(CMinusParser.VarDeclarationContext ctx) {
        return declBindings.get(ctx);
    }

    public SymbolTable.SymbolEntry getFunBinding(CMinusParser.FunDeclarationContext ctx) {
        return funBindings.get(ctx);
    }

    public SymbolTable.SymbolEntry getCallBinding(CMinusParser.CallContext ctx) {
        return callBindings.get(ctx);
    }

    /**
     * Si la expresion es unicamente un identificador sin indexar (p. ej. "datos" o "a"),
     * devuelve su VarContext; en caso contrario devuelve null.
     */
    public CMinusParser.VarContext extractPlainVar(CMinusParser.ExpressionContext exprCtx) {
        if (exprCtx == null || exprCtx.var() != null || exprCtx.logicalOrExpression() == null) {
            return null;
        }
        CMinusParser.LogicalOrExpressionContext lo = exprCtx.logicalOrExpression();
        if (lo.logicalAndExpression().size() != 1) return null;
        CMinusParser.LogicalAndExpressionContext la = lo.logicalAndExpression(0);
        if (la.simpleExpression().size() != 1) return null;
        CMinusParser.SimpleExpressionContext se = la.simpleExpression(0);
        if (se.relop() != null) return null;
        CMinusParser.AdditiveExpressionContext ae = se.additiveExpression(0);
        if (ae.term().size() != 1) return null;
        CMinusParser.TermContext t = ae.term(0);
        if (t.unaryExpression().size() != 1) return null;
        CMinusParser.UnaryExpressionContext ue = t.unaryExpression(0);
        if (ue.factor() == null) return null;
        CMinusParser.FactorContext f = ue.factor();
        if (f.var() != null && f.var().expression() == null) {
            return f.var();
        }
        return null;
    }

    private void addError(int line, String msg) {
        errors.add("Error semantico (linea " + line + "): " + msg);
    }

    private SymbolTable.Type mapType(CMinusParser.TypeSpecifierContext ctx) {
        if (ctx == null) return SymbolTable.Type.ERROR;
        if (ctx.INT() != null) return SymbolTable.Type.INT;
        if (ctx.VOID() != null) return SymbolTable.Type.VOID;
        if (ctx.CHAR() != null) return SymbolTable.Type.CHAR;
        if (ctx.BOOL() != null) return SymbolTable.Type.BOOL;
        return SymbolTable.Type.ERROR;
    }

    private SymbolTable.Type setType(ParseTree node, SymbolTable.Type t) {
        exprTypes.put(node, t);
        return t;
    }

    @Override
    public SymbolTable.Type visitProgram(CMinusParser.ProgramContext ctx) {
        List<CMinusParser.DeclarationContext> decls = ctx.declaration();
        for (CMinusParser.DeclarationContext d : decls) {
            visit(d);
        }

        // La ultima declaracion del programa debe ser void main(void)
        if (decls.isEmpty()) {
            addError(1, "el programa no contiene declaraciones");
        } else {
            CMinusParser.DeclarationContext last = decls.get(decls.size() - 1);
            boolean validMain = false;
            if (last.funDeclaration() != null) {
                CMinusParser.FunDeclarationContext mainCtx = last.funDeclaration();
                SymbolTable.Type ret = mapType(mainCtx.typeSpecifier());
                String name = mainCtx.ID().getText();
                boolean voidParams = mainCtx.params().VOID() != null;
                if ("main".equals(name) && ret == SymbolTable.Type.VOID && voidParams) {
                    validMain = true;
                }
            }
            if (!validMain) {
                int line = last.getStart().getLine();
                addError(line, "la ultima declaracion del programa debe ser void main(void)");
            }
        }
        return SymbolTable.Type.VOID;
    }

    @Override
    public SymbolTable.Type visitVarDeclaration(CMinusParser.VarDeclarationContext ctx) {
        int line = ctx.start.getLine();
        SymbolTable.Type t = mapType(ctx.typeSpecifier());
        String name = ctx.ID().getText();
        boolean isArray = ctx.NUM() != null;
        int arraySize = 0;

        if (t == SymbolTable.Type.VOID) {
            addError(line, "la variable '" + name + "' no puede ser de tipo void");
            t = SymbolTable.Type.ERROR;
        }

        SymbolTable.SymbolEntry existing = symbolTable.lookupInCurrent(name);
        if (existing != null) {
            if (existing.predefined) {
                addError(line, "no se puede redeclarar el identificador predefinido '" + name + "'");
            } else {
                addError(line, "identificador '" + name + "' ya declarado en este ambito");
            }
            return SymbolTable.Type.ERROR;
        }

        if (isArray) {
            arraySize = Integer.parseInt(ctx.NUM().getText());
            if (arraySize <= 0) {
                addError(line, "el tamano del array '" + name + "' debe ser mayor que cero");
            }
        }

        boolean isGlobal = symbolTable.isGlobalScope();
        int offset = 0;
        if (!isGlobal) {
            int sizeBytes = isArray ? Math.max(arraySize, 1) * 4 : 4;
            nextLocalOffset += sizeBytes;
            offset = -nextLocalOffset; // Base del elemento [0] en la direccion mas baja del bloque
        }

        SymbolTable.Kind kind = isArray ? SymbolTable.Kind.ARRAY : SymbolTable.Kind.VAR;
        SymbolTable.SymbolEntry entry = new SymbolTable.SymbolEntry(
                name, kind, t, isArray, arraySize, line, false, t, isGlobal, offset
        );
        symbolTable.declare(entry);
        declBindings.put(ctx, entry);
        return t;
    }

    @Override
    public SymbolTable.Type visitFunDeclaration(CMinusParser.FunDeclarationContext ctx) {
        int line = ctx.start.getLine();
        SymbolTable.Type retType = mapType(ctx.typeSpecifier());
        String name = ctx.ID().getText();

        SymbolTable.SymbolEntry existing = symbolTable.lookupInCurrent(name);
        if (existing != null) {
            if (existing.predefined) {
                addError(line, "no se puede redeclarar la funcion predefinida '" + name + "'");
            } else {
                addError(line, "la funcion '" + name + "' ya esta declarada en este ambito");
            }
        }

        SymbolTable.SymbolEntry fnEntry = new SymbolTable.SymbolEntry(
                name, SymbolTable.Kind.FUNC, retType, false, 0, line, false, retType, true, 0
        );

        // Extraer parametros antes de entrar al ambito de la funcion
        if (ctx.params().paramList() != null) {
            for (CMinusParser.ParamContext pCtx : ctx.params().paramList().param()) {
                int pLine = pCtx.start.getLine();
                SymbolTable.Type pType = mapType(pCtx.typeSpecifier());
                String pName = pCtx.ID().getText();
                boolean pArray = pCtx.getText().endsWith("[]");
                if (pType == SymbolTable.Type.VOID) {
                    addError(pLine, "el parametro '" + pName + "' no puede ser de tipo void");
                    pType = SymbolTable.Type.ERROR;
                }
                fnEntry.params.add(new SymbolTable.ParamInfo(pName, pType, pArray, pLine));
            }
        }

        if (existing == null) {
            symbolTable.declare(fnEntry);
        }
        funBindings.put(ctx, fnEntry);

        String prevFnName = currentFunctionName;
        SymbolTable.Type prevRetType = currentFunctionReturnType;
        int prevOffset = nextLocalOffset;

        currentFunctionName = name;
        currentFunctionReturnType = retType;
        // Reservamos -4(s0) para ra y -8(s0) para el s0 anterior
        nextLocalOffset = 8;

        symbolTable.enterScope("func:" + name);

        // Parametros en el mismo ambito que las variables declaradas al inicio del cuerpo
        for (SymbolTable.ParamInfo p : fnEntry.params) {
            if (symbolTable.lookupInCurrent(p.name) != null) {
                addError(p.line, "parametro '" + p.name + "' duplicado en la funcion '" + name + "'");
            } else {
                nextLocalOffset += 4;
                SymbolTable.SymbolEntry pEntry = new SymbolTable.SymbolEntry(
                        p.name, SymbolTable.Kind.PARAM, p.type, p.isArray, 0, p.line,
                        false, p.type, false, -nextLocalOffset
                );
                symbolTable.declare(pEntry);
                fnEntry.paramEntries.add(pEntry);
            }
        }

        // Cuerpo de la funcion sin crear un segundo ambito extra para el compoundStmt raiz
        CMinusParser.CompoundStmtContext body = ctx.compoundStmt();
        for (CMinusParser.VarDeclarationContext vDecl : body.localDeclarations().varDeclaration()) {
            visit(vDecl);
        }
        for (CMinusParser.StatementContext st : body.statementList().statement()) {
            visit(st);
        }

        // Tamano total del registro de activacion alineado a 16 bytes
        fnEntry.frameSize = ((nextLocalOffset + 15) / 16) * 16;

        symbolTable.exitScope();
        currentFunctionName = prevFnName;
        currentFunctionReturnType = prevRetType;
        nextLocalOffset = prevOffset;

        return retType;
    }

    @Override
    public SymbolTable.Type visitCompoundStmt(CMinusParser.CompoundStmtContext ctx) {
        symbolTable.enterScope("block");
        visitChildren(ctx);
        symbolTable.exitScope();
        return SymbolTable.Type.VOID;
    }

    @Override
    public SymbolTable.Type visitSelectionStmt(CMinusParser.SelectionStmtContext ctx) {
        SymbolTable.Type cond = visit(ctx.expression());
        if (cond == SymbolTable.Type.VOID) {
            addError(ctx.expression().start.getLine(), "la condicion de if no puede ser de tipo void");
        }
        for (CMinusParser.StatementContext st : ctx.statement()) {
            visit(st);
        }
        return SymbolTable.Type.VOID;
    }

    @Override
    public SymbolTable.Type visitIterationStmt(CMinusParser.IterationStmtContext ctx) {
        if (ctx.WHILE() != null) {
            SymbolTable.Type cond = visit(ctx.expression());
            if (cond == SymbolTable.Type.VOID) {
                addError(ctx.expression().start.getLine(), "la condicion de while no puede ser de tipo void");
            }
            visit(ctx.statement());
        } else {
            for (CMinusParser.ExpressionStmtContext es : ctx.expressionStmt()) {
                visit(es);
            }
            if (ctx.expression() != null) {
                visit(ctx.expression());
            }
            visit(ctx.statement());
        }
        return SymbolTable.Type.VOID;
    }

    @Override
    public SymbolTable.Type visitReturnStmt(CMinusParser.ReturnStmtContext ctx) {
        int line = ctx.start.getLine();
        if (currentFunctionReturnType == SymbolTable.Type.VOID) {
            if (ctx.expression() != null) {
                visit(ctx.expression());
                addError(line, "una funcion void ('" + currentFunctionName + "') no puede devolver un valor");
            }
        } else {
            if (ctx.expression() == null) {
                addError(line, "una funcion " + currentFunctionReturnType.name().toLowerCase()
                        + " ('" + currentFunctionName + "') debe devolver un valor en return");
            } else {
                SymbolTable.Type exprT = visit(ctx.expression());
                if (exprT == SymbolTable.Type.VOID) {
                    addError(line, "no se puede devolver una expresion de tipo void");
                } else if (exprT != SymbolTable.Type.ERROR && exprT != currentFunctionReturnType) {
                    addError(line, "tipo de retorno incompatible en '" + currentFunctionName + "'");
                }
            }
        }
        return SymbolTable.Type.VOID;
    }

    @Override
    public SymbolTable.Type visitExpression(CMinusParser.ExpressionContext ctx) {
        if (ctx.var() != null && ctx.expression() != null) {
            int line = ctx.start.getLine();
            SymbolTable.Type lhsType = visit(ctx.var());
            SymbolTable.Type rhsType = visit(ctx.expression());
            SymbolTable.SymbolEntry entry = varBindings.get(ctx.var());

            if (entry != null && entry.kind == SymbolTable.Kind.FUNC) {
                addError(line, "no se puede asignar un valor a la funcion '" + entry.name + "'");
                return setType(ctx, SymbolTable.Type.ERROR);
            }
            if (entry != null && entry.isArray && ctx.var().expression() == null) {
                addError(line, "no se puede asignar directamente al array '" + entry.name + "' sin indexar");
                return setType(ctx, SymbolTable.Type.ERROR);
            }
            if (lhsType == SymbolTable.Type.VOID || rhsType == SymbolTable.Type.VOID) {
                addError(line, "operacion de asignacion invalida con tipo void");
                return setType(ctx, SymbolTable.Type.ERROR);
            }
            if (lhsType != SymbolTable.Type.ERROR && rhsType != SymbolTable.Type.ERROR && lhsType != rhsType) {
                addError(line, "tipos incompatibles en la asignacion");
            }
            return setType(ctx, lhsType);
        }
        SymbolTable.Type t = visit(ctx.logicalOrExpression());
        return setType(ctx, t);
    }

    @Override
    public SymbolTable.Type visitVar(CMinusParser.VarContext ctx) {
        int line = ctx.start.getLine();
        String name = ctx.ID().getText();
        SymbolTable.SymbolEntry entry = symbolTable.lookup(name);

        if (entry == null) {
            addError(line, "la variable '" + name + "' no esta declarada");
            return setType(ctx, SymbolTable.Type.ERROR);
        }
        if (entry.kind == SymbolTable.Kind.FUNC) {
            addError(line, "la funcion '" + name + "' no puede usarse como variable");
            return setType(ctx, SymbolTable.Type.ERROR);
        }

        varBindings.put(ctx, entry);
        boolean indexed = ctx.expression() != null;

        if (indexed) {
            SymbolTable.Type idxType = visit(ctx.expression());
            if (!entry.isArray) {
                addError(line, "la variable simple '" + name + "' no se puede indexar");
            }
            if (idxType != SymbolTable.Type.ERROR && idxType != SymbolTable.Type.INT) {
                addError(line, "el indice del array '" + name + "' debe ser de tipo int");
            }
        }
        return setType(ctx, entry.type);
    }

    @Override
    public SymbolTable.Type visitCall(CMinusParser.CallContext ctx) {
        int line = ctx.start.getLine();
        String name = ctx.ID().getText();
        SymbolTable.SymbolEntry entry = symbolTable.lookup(name);

        if (entry == null) {
            addError(line, "la funcion '" + name + "' no esta declarada");
            if (ctx.args() != null) {
                for (CMinusParser.ExpressionContext arg : ctx.args().expression()) {
                    visit(arg);
                }
            }
            return setType(ctx, SymbolTable.Type.ERROR);
        }
        if (entry.kind != SymbolTable.Kind.FUNC) {
            addError(line, "'" + name + "' no es una funcion y no puede llamarse");
            return setType(ctx, SymbolTable.Type.ERROR);
        }

        callBindings.put(ctx, entry);

        List<CMinusParser.ExpressionContext> argExprs =
                ctx.args() != null ? ctx.args().expression() : Collections.emptyList();

        if (argExprs.size() != entry.params.size()) {
            addError(line, "numero incorrecto de argumentos en la llamada a '" + name
                    + "': se esperaban " + entry.params.size() + " y se recibieron " + argExprs.size());
        }

        int limit = Math.min(argExprs.size(), entry.params.size());
        for (int i = 0; i < argExprs.size(); i++) {
            CMinusParser.ExpressionContext argCtx = argExprs.get(i);
            SymbolTable.Type argType = visit(argCtx);
            if (argType == SymbolTable.Type.VOID) {
                addError(line, "no se puede pasar una expresion de tipo void como argumento a '" + name + "'");
            }
            if (i < limit) {
                SymbolTable.ParamInfo param = entry.params.get(i);
                boolean argIsWholeArray = isWholeArrayArg(argCtx);
                if (param.isArray && !argIsWholeArray) {
                    addError(line, "el parametro '" + param.name + "' de '" + name + "' espera un array");
                }
                if (!param.isArray && argIsWholeArray) {
                    addError(line, "no se puede pasar el array completo al parametro no-array '" + param.name + "'");
                }
                if (argType != SymbolTable.Type.ERROR && argType != SymbolTable.Type.VOID
                        && param.type != SymbolTable.Type.ERROR && argType != param.type) {
                    addError(line, "tipo incompatible en el argumento '" + param.name + "' de '" + name + "'");
                }
            }
        }

        return setType(ctx, entry.returnType);
    }

    private boolean isWholeArrayArg(CMinusParser.ExpressionContext exprCtx) {
        CMinusParser.VarContext v = extractPlainVar(exprCtx);
        if (v == null) return false;
        SymbolTable.SymbolEntry e = varBindings.get(v);
        return e != null && e.isArray;
    }

    @Override
    public SymbolTable.Type visitLogicalOrExpression(CMinusParser.LogicalOrExpressionContext ctx) {
        if (ctx.logicalAndExpression().size() == 1) {
            return setType(ctx, visit(ctx.logicalAndExpression(0)));
        }
        for (CMinusParser.LogicalAndExpressionContext sub : ctx.logicalAndExpression()) {
            SymbolTable.Type t = visit(sub);
            if (t == SymbolTable.Type.VOID) {
                addError(ctx.start.getLine(), "operador '||' no admite tipo void");
            }
        }
        return setType(ctx, SymbolTable.Type.INT);
    }

    @Override
    public SymbolTable.Type visitLogicalAndExpression(CMinusParser.LogicalAndExpressionContext ctx) {
        if (ctx.simpleExpression().size() == 1) {
            return setType(ctx, visit(ctx.simpleExpression(0)));
        }
        for (CMinusParser.SimpleExpressionContext sub : ctx.simpleExpression()) {
            SymbolTable.Type t = visit(sub);
            if (t == SymbolTable.Type.VOID) {
                addError(ctx.start.getLine(), "operador '&&' no admite tipo void");
            }
        }
        return setType(ctx, SymbolTable.Type.INT);
    }

    @Override
    public SymbolTable.Type visitSimpleExpression(CMinusParser.SimpleExpressionContext ctx) {
        SymbolTable.Type left = visit(ctx.additiveExpression(0));
        if (ctx.relop() != null) {
            SymbolTable.Type right = visit(ctx.additiveExpression(1));
            if (left == SymbolTable.Type.VOID || right == SymbolTable.Type.VOID) {
                addError(ctx.start.getLine(), "comparacion invalida con tipo void");
            }
            return setType(ctx, SymbolTable.Type.INT);
        }
        return setType(ctx, left);
    }

    @Override
    public SymbolTable.Type visitAdditiveExpression(CMinusParser.AdditiveExpressionContext ctx) {
        SymbolTable.Type t = visit(ctx.term(0));
        for (int i = 1; i < ctx.term().size(); i++) {
            SymbolTable.Type rhs = visit(ctx.term(i));
            if (t == SymbolTable.Type.VOID || rhs == SymbolTable.Type.VOID) {
                addError(ctx.start.getLine(), "operacion aritmetica invalida con tipo void");
                t = SymbolTable.Type.ERROR;
            } else if (t != SymbolTable.Type.ERROR && rhs != SymbolTable.Type.ERROR && t != rhs) {
                addError(ctx.start.getLine(), "mezcla de tipos no permitida en expresion aritmetica");
                t = SymbolTable.Type.ERROR;
            }
        }
        return setType(ctx, t);
    }

    @Override
    public SymbolTable.Type visitTerm(CMinusParser.TermContext ctx) {
        SymbolTable.Type t = visit(ctx.unaryExpression(0));
        for (int i = 1; i < ctx.unaryExpression().size(); i++) {
            SymbolTable.Type rhs = visit(ctx.unaryExpression(i));
            if (t == SymbolTable.Type.VOID || rhs == SymbolTable.Type.VOID) {
                addError(ctx.start.getLine(), "operacion aritmetica invalida con tipo void");
                t = SymbolTable.Type.ERROR;
            } else if (t != SymbolTable.Type.ERROR && rhs != SymbolTable.Type.ERROR && t != rhs) {
                addError(ctx.start.getLine(), "mezcla de tipos no permitida en termino");
                t = SymbolTable.Type.ERROR;
            }
        }
        return setType(ctx, t);
    }

    @Override
    public SymbolTable.Type visitUnaryExpression(CMinusParser.UnaryExpressionContext ctx) {
        if (ctx.unaryExpression() != null) {
            SymbolTable.Type inner = visit(ctx.unaryExpression());
            if (inner == SymbolTable.Type.VOID) {
                addError(ctx.start.getLine(), "operador unario no aplicable a tipo void");
                return setType(ctx, SymbolTable.Type.ERROR);
            }
            return setType(ctx, inner);
        }
        return setType(ctx, visit(ctx.factor()));
    }

    @Override
    public SymbolTable.Type visitFactor(CMinusParser.FactorContext ctx) {
        if (ctx.expression() != null) {
            return setType(ctx, visit(ctx.expression()));
        }
        if (ctx.var() != null) {
            SymbolTable.Type vt = visit(ctx.var());
            SymbolTable.SymbolEntry e = varBindings.get(ctx.var());
            if (e != null && e.isArray && ctx.var().expression() == null && !isDirectCallArgument(ctx)) {
                addError(ctx.start.getLine(), "el array '" + e.name
                        + "' solo puede usarse indexado o como argumento de array");
                return setType(ctx, SymbolTable.Type.ERROR);
            }
            return setType(ctx, vt);
        }
        if (ctx.call() != null) {
            SymbolTable.Type ct = visit(ctx.call());
            if (ct == SymbolTable.Type.VOID && !isStandaloneStatementCall(ctx)) {
                addError(ctx.start.getLine(), "una funcion void no puede usarse dentro de una expresion");
                return setType(ctx, SymbolTable.Type.ERROR);
            }
            return setType(ctx, ct);
        }
        if (ctx.NUM() != null) {
            return setType(ctx, SymbolTable.Type.INT);
        }
        if (ctx.CHAR_LITERAL() != null) {
            return setType(ctx, SymbolTable.Type.CHAR);
        }
        if (ctx.TRUE() != null || ctx.FALSE() != null) {
            return setType(ctx, SymbolTable.Type.BOOL);
        }
        return setType(ctx, SymbolTable.Type.ERROR);
    }

    /** Comprueba si este factor es directamente un argumento sin envolver en ninguna operacion. */
    private boolean isDirectCallArgument(CMinusParser.FactorContext factorCtx) {
        RuleContext cur = factorCtx.getParent();
        if (cur instanceof CMinusParser.UnaryExpressionContext u && u.unaryExpression() == null) {
            cur = u.getParent();
        } else return false;
        if (cur instanceof CMinusParser.TermContext t && t.unaryExpression().size() == 1) {
            cur = t.getParent();
        } else return false;
        if (cur instanceof CMinusParser.AdditiveExpressionContext a && a.term().size() == 1) {
            cur = a.getParent();
        } else return false;
        if (cur instanceof CMinusParser.SimpleExpressionContext s && s.relop() == null) {
            cur = s.getParent();
        } else return false;
        if (cur instanceof CMinusParser.LogicalAndExpressionContext la && la.simpleExpression().size() == 1) {
            cur = la.getParent();
        } else return false;
        if (cur instanceof CMinusParser.LogicalOrExpressionContext lo && lo.logicalAndExpression().size() == 1) {
            cur = lo.getParent();
        } else return false;
        if (cur instanceof CMinusParser.ExpressionContext ex && ex.var() == null) {
            return ex.getParent() instanceof CMinusParser.ArgsContext;
        }
        return false;
    }

    private boolean isStandaloneStatementCall(CMinusParser.FactorContext factorCtx) {
        RuleContext cur = factorCtx.getParent();
        while (cur != null) {
            if (cur instanceof CMinusParser.ExpressionStmtContext) {
                return true;
            }
            if (cur instanceof CMinusParser.UnaryExpressionContext uCtx && uCtx.unaryExpression() != null) {
                return false;
            }
            if (cur instanceof CMinusParser.TermContext tCtx && tCtx.unaryExpression().size() > 1) {
                return false;
            }
            if (cur instanceof CMinusParser.AdditiveExpressionContext aCtx && aCtx.term().size() > 1) {
                return false;
            }
            if (cur instanceof CMinusParser.SimpleExpressionContext sCtx && sCtx.relop() != null) {
                return false;
            }
            if (cur instanceof CMinusParser.LogicalAndExpressionContext laCtx && laCtx.simpleExpression().size() > 1) {
                return false;
            }
            if (cur instanceof CMinusParser.LogicalOrExpressionContext loCtx && loCtx.logicalAndExpression().size() > 1) {
                return false;
            }
            if (cur instanceof CMinusParser.ExpressionContext eCtx && eCtx.var() != null) {
                return false;
            }
            if (cur instanceof CMinusParser.SelectionStmtContext
                    || cur instanceof CMinusParser.IterationStmtContext
                    || cur instanceof CMinusParser.ReturnStmtContext
                    || cur instanceof CMinusParser.ArgsContext) {
                return false;
            }
            cur = cur.getParent();
        }
        return false;
    }
}