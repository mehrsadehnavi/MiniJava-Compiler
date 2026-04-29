import gen.MiniJavaListener;
import gen.MiniJavaParser;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.TerminalNode;

public class ProgramPrinter implements MiniJavaListener {

    StringBuilder result = new StringBuilder();
    int tabCounter = 0;

    public void expressionReplacement(String x) {
        String[] arrStr = x.split("\\*\\*", 2);
        if (x.contains("\\*\\*")) {
            System.out.println("Math.pow(" + arrStr[0] + "," + arrStr[0] + ")");
        } else if (x.contains("<>")) {
            System.out.print("!");
        }
    }

    public String tabs() {
        StringBuilder tab = new StringBuilder();
        for (int i = 0; i < tabCounter; i++)
            tab.append("\t");
        return tab.toString();
    }

    @Override
    public void enterProgram(MiniJavaParser.ProgramContext ctx) {
        System.out.println("Program Starts");
    }

    @Override
    public void exitProgram(MiniJavaParser.ProgramContext ctx) {
        System.out.println(result);
        System.out.println("---------------------------------\nProgram Exits");
    }

    @Override
    public void enterMainClass(MiniJavaParser.MainClassContext ctx) {
        System.out.println("Program Enters Main Class\n---------------------------------");
        result.append("class " + ctx.className.getText() + "{ \n");
        tabCounter++;
    }

    @Override
    public void exitMainClass(MiniJavaParser.MainClassContext ctx) {
        result.append("\n}\n");
        tabCounter--;

    }

    @Override
    public void enterMainMethod(MiniJavaParser.MainMethodContext ctx) {
        result.append(tabs() + "public static void main" + "(" + ctx.type().getText() + " " + ctx.mainMethodName.getText() + ")" + "{\n");
        tabCounter++;
    }

    @Override
    public void exitMainMethod(MiniJavaParser.MainMethodContext ctx) {
        tabCounter--;
        result.append("\n" + tabs() + "}");
    }

    @Override
    public void enterClassDeclaration(MiniJavaParser.ClassDeclarationContext ctx) {
        int index = 1; //minimum identifier is 1, because at least we have class name

        result.append("\n" + tabs() + "class " + ctx.className.getText());
        if (ctx.getText().contains("inherits")) {
            index++;
            result.append(" extends " + ctx.inheritName.getText());
        }

        if (ctx.getText().contains("implements")) {
            result.append(" implements ");
            int counter = ctx.Identifier().size(); //identifier counter
            for (int i = index; i < counter; i++) {
                result.append(ctx.Identifier(i).getText());
                if (i != (counter - 1))
                    result.append(", ");
            }
        }
        result.append("{ \n");
//        string.append(ctx.fieldDeclaration() + ctx.methodDeclaration()); //TODO need to adjust
    }

    @Override
    public void exitClassDeclaration(MiniJavaParser.ClassDeclarationContext ctx) {
        tabCounter--;
        result.append("\n" + tabs() + "}\n");
    }

    @Override
    public void enterInterfaceDeclaration(MiniJavaParser.InterfaceDeclarationContext ctx) {
//        string.append("interface "+ctx.interfaceName.getText()+"{"+ctx.fieldDeclaration() + ctx.interfaceMethodDeclaration());
        result.append("\ninterface " + ctx.interfaceName.getText() + " {\n");
        tabCounter++;
    }

    @Override
    public void exitInterfaceDeclaration(MiniJavaParser.InterfaceDeclarationContext ctx) {
        tabCounter--;
        result.append("\n" + tabs() + "}\n");
    }

    @Override
    public void enterInterfaceMethodDeclaration(MiniJavaParser.InterfaceMethodDeclarationContext ctx) {
        result.append(tabs());

        if (ctx.accessModifier() != null)
            result.append(ctx.accessModifier().getText() + " ");

        if (ctx.returnType() != null)
            result.append(ctx.returnType().getText().replaceAll("number", "int") + " " /*+ ctx.interfaceMethodDeclarationName.getText()*/);

        if (ctx.parameterList() != null) {
            if (ctx.parameterList().parameter().size() > 0) {
                result.append("(");
                int counter = ctx.parameterList().parameter().size(); //parameters counter TODO Important
                for (int i = 0; i < counter; i++) {
                    result.append(ctx.parameterList().parameter(i).type().getText().replaceAll("number","int") + " " + ctx.parameterList().parameter(0).parameterName.getText());
                    if (i != (counter - 1))
                        result.append(", ");
                }
                result.append(")");
            }
        } else
            result.append("() ");

    }

    @Override
    public void exitInterfaceMethodDeclaration(MiniJavaParser.InterfaceMethodDeclarationContext ctx) {
//        tab_counter--;
    }

    @Override
    public void enterFieldDeclaration(MiniJavaParser.FieldDeclarationContext ctx) {
//        tab_counter++;
        result.append(tabs());

        if (ctx.accessModifier() != null)
            result.append(ctx.accessModifier().getText() + " ");

        if (ctx.getText().contains("final"))
            result.append("final ");

        result.append(ctx.type().getText().replaceAll("number", "int") + " " + ctx.fieldDeclarationName.getText());

        if (ctx.expression() != null)
            result.append(" = " + ctx.expression().getText() + ";\n"); //TODO have a problem, write twice
    }

    @Override
    public void exitFieldDeclaration(MiniJavaParser.FieldDeclarationContext ctx) {
    }

    @Override
    public void enterLocalDeclaration(MiniJavaParser.LocalDeclarationContext ctx) {
//        tab_counter++;
        //duplicate with enterLocalVarDeclaration, dont use that
        result.append(tabs() + ctx.type().getText().replaceAll("number", "int") + " " + ctx.localDeclarationName.getText() + ";\n");
//        tab_counter--;
    }

    @Override
    public void exitLocalDeclaration(MiniJavaParser.LocalDeclarationContext ctx) {
        //dont need it, handle in (exitMethodDeclaration)
    }

    @Override
    public void enterMethodDeclaration(MiniJavaParser.MethodDeclarationContext ctx) {
        tabCounter++;
        result.append(tabs());
        if (ctx.Override() != null)
            result.append("@override ");

        if (ctx.accessModifier() != null)
            result.append(ctx.accessModifier().getText() + " ");

        result.append(ctx.returnType().getText().replaceAll("number","int") + " " + ctx.methodDeclarationName.getText() + " ");

        if (ctx.parameterList() != null) {
            if (ctx.parameterList().parameter().size() > 0) {
                result.append("(");
                int counter = ctx.parameterList().parameter().size(); //parameters counter TODO Important
                for (int i = 0; i < counter; i++) {
                    result.append(ctx.parameterList().parameter(i).type().getText().replaceAll("number", "int") + " " + ctx.parameterList().parameter(i).parameterName.getText());
                    if (i != (counter - 1))
                        result.append(", ");
                }
                result.append(")");
            }
        } else
            result.append("() ");

//        string.append("{ \n" + tabs() + ctx.methodBody().getText() + "\n}");
        result.append("{ \n");
        tabCounter++;
    }


    @Override
    public void exitMethodDeclaration(MiniJavaParser.MethodDeclarationContext ctx) {
        result.append("\n" + tabs() + "}\n");
        tabCounter--;

    }

    @Override
    public void enterParameterList(MiniJavaParser.ParameterListContext ctx) {

    }

    @Override
    public void exitParameterList(MiniJavaParser.ParameterListContext ctx) {
    }

    @Override
    public void enterParameter(MiniJavaParser.ParameterContext ctx) {

//        string.append(ctx.parameterName);
    }

    @Override
    public void exitParameter(MiniJavaParser.ParameterContext ctx) {
    }

    @Override
    public void enterMethodBody(MiniJavaParser.MethodBodyContext ctx) {
//        tab_counter++;
//        string.append(tabs());
//        if (ctx.statement() != null) {
//            int counter = ctx.statement().size(); //statements counter
//            for (int i = 0; i < counter; i++) {
//                if (ctx.statement(i).getText().contains("print"))
//                    string.append(tabs() + ctx.statement(i).getText().replaceAll("print", "System.out.print") + "\n");
////                else
////                    string.append(tabs() + ctx.statement(i).getText() + "\n");
//            }
//        }

    }

    @Override
    public void exitMethodBody(MiniJavaParser.MethodBodyContext ctx) {
        if (ctx.expression() != null) {
            result.append("\n\n" + tabs() + "return " + ctx.expression().getText() + ";\n");
        }
    }

    @Override
    public void enterType(MiniJavaParser.TypeContext ctx) {
    }

    @Override
    public void exitType(MiniJavaParser.TypeContext ctx) {
    }

    @Override
    public void enterBooleanType(MiniJavaParser.BooleanTypeContext ctx) {

    }

    @Override
    public void exitBooleanType(MiniJavaParser.BooleanTypeContext ctx) {
    }

    @Override
    public void enterReturnType(MiniJavaParser.ReturnTypeContext ctx) {
    }

    @Override
    public void exitReturnType(MiniJavaParser.ReturnTypeContext ctx) {
    }

    @Override
    public void enterAccessModifier(MiniJavaParser.AccessModifierContext ctx) {
    }

    @Override
    public void exitAccessModifier(MiniJavaParser.AccessModifierContext ctx) {
    }

    @Override
    public void enterNestedStatement(MiniJavaParser.NestedStatementContext ctx) {
//        if (ctx.statement() != null) {
//            int counter = ctx.statement().size();
//            for (int i = 0; i < counter; i++) {
//                if (ctx.statement(i).getText().contains("if")) {
//                    string.append(tabs() + "if (" + ctx.statement(i).getText() + ")");
//                }
//            }
//        }
//        string.append("\n------------------size: " + ctx.statement().size());
    }

    @Override
    public void exitNestedStatement(MiniJavaParser.NestedStatementContext ctx) {

    }

    @Override
    public void enterIfElseStatement(MiniJavaParser.IfElseStatementContext ctx) {
        result.append("\n" + tabs());
        tabCounter++;
        result.append("if " + ctx.LP().getText() + ctx.expression().getText().replaceAll("<>","!") + ctx.RP().getText() + "{\n");
//                tabs() + ctx.ifBlock().statement().getText().replaceAll("print", "System.out.print"));
//        tabCounter--;
    }

    @Override
    public void exitIfElseStatement(MiniJavaParser.IfElseStatementContext ctx) {
        result.append("\n");
    }

    @Override
    public void enterWhileStatement(MiniJavaParser.WhileStatementContext ctx) {
        result.append("\n" + tabs() + "while " + ctx.LP().getText() + ctx.expression().getText().replaceAll("<>","!") + ctx.RP().getText() + " {");
        tabCounter++;
    }

    @Override
    public void exitWhileStatement(MiniJavaParser.WhileStatementContext ctx) {
        tabCounter--;
        result.append("\n" + tabs() + "}\n");
    }

    @Override
    public void enterPrintStatement(MiniJavaParser.PrintStatementContext ctx) {
        result.append(tabs() + "System.out.print" + ctx.LP().getText() + ctx.expression().getText() + ctx.RP().getText() + ";\n");
    }

    @Override
    public void exitPrintStatement(MiniJavaParser.PrintStatementContext ctx) {
    }

    @Override
    public void enterVariableAssignmentStatement(MiniJavaParser.VariableAssignmentStatementContext ctx) {
        if (ctx.expression() != null) {
            if (ctx.expression().size() > 0) {
                int counter = ctx.expression().size();
                for (int i = 0; i < counter; i += 2) {
                    result.append(tabs() + ctx.expression(i).getText() + " = " + ctx.expression(i + 1).getText() + ";\n");
                }
            }
        }
    }

    @Override
    public void exitVariableAssignmentStatement(MiniJavaParser.VariableAssignmentStatementContext ctx) {
    }


    @Override
    public void enterArrayAssignmentStatement(MiniJavaParser.ArrayAssignmentStatementContext ctx) {
        result.append(tabs() + ctx.Identifier().getText() + " " + ctx.LSB().getText() + " " + ctx.expression().get(0) + " " + ctx.RSB().getText() + " = " + ctx.expression(1) + ";\n");
    }

    @Override
    public void exitArrayAssignmentStatement(MiniJavaParser.ArrayAssignmentStatementContext ctx) {
        //System.out.println(";");
//        string.append(";");
    }

    @Override
    public void enterLocalVarDeclaration(MiniJavaParser.LocalVarDeclarationContext ctx) { ////duplicate with enterLocalDeclaration, dont use that
        String s = ctx.getText();

        if (s.contains("number")) {
            String variableName = ctx.localDeclaration().getText().substring(6, s.length() - 1);
        }
        if (s.contains("boolean")) {
            String variableName = ctx.localDeclaration().getText().substring(7, s.length() - 1);
            result.append(tabs() + "boolean " + variableName + ";\n");
        }
    }

    @Override
    public void exitLocalVarDeclaration(MiniJavaParser.LocalVarDeclarationContext ctx) {
//        System.out.println(";");
    }

    @Override
    public void enterExpressioncall(MiniJavaParser.ExpressioncallContext ctx) {
        //System.out.print(ctx.expression().getText());
//        string.append(ctx.expression().getText());
    }

    @Override
    public void exitExpressioncall(MiniJavaParser.ExpressioncallContext ctx) {
        //System.out.println(";");
//        string.append(";");
    }

    @Override
    public void enterIfBlock(MiniJavaParser.IfBlockContext ctx) {
//        System.out.println("if(" + ctx.statement().getText() + ") {");
        //string.append("if(" + ctx.statement().getText() + ") {");
    }

    @Override
    public void exitIfBlock(MiniJavaParser.IfBlockContext ctx) {
        tabCounter--;
        result.append(tabs() + "}");
    }

    @Override
    public void enterElseBlock(MiniJavaParser.ElseBlockContext ctx) {
        result.append("else {\n");
        tabCounter++;
    }

    @Override
    public void exitElseBlock(MiniJavaParser.ElseBlockContext ctx) {
        tabCounter--;
        result.append(tabs() + "}");
    }

    @Override
    public void enterWhileBlock(MiniJavaParser.WhileBlockContext ctx) {
        result.append("\n");
    }

    @Override
    public void exitWhileBlock(MiniJavaParser.WhileBlockContext ctx) {
    }

    @Override
    public void enterLtExpression(MiniJavaParser.LtExpressionContext ctx) {
    }

    @Override
    public void exitLtExpression(MiniJavaParser.LtExpressionContext ctx) {
        //????????????????????????????????
    }

    @Override
    public void enterObjectInstantiationExpression(MiniJavaParser.ObjectInstantiationExpressionContext ctx) {
//        string.append("new" + ctx.objectInstantiationExpressionName + ctx.LP().getText() + ctx.RP().getText());
    }

    @Override
    public void exitObjectInstantiationExpression(MiniJavaParser.ObjectInstantiationExpressionContext ctx) {
//        string.append(";");
    }

    @Override
    public void enterArrayInstantiationExpression(MiniJavaParser.ArrayInstantiationExpressionContext ctx) {
//        String s = ctx.getText();
//        if(s.contains("number"))
//            //System.out.println("new" + "int" + ctx.LSB().getText() + ctx.expression().getText() + ctx.RSB().getText());
//            string.append("new" + "int" + ctx.LSB().getText() + ctx.expression().getText() + ctx.RSB().getText());
//        else if(s.contains("boolean"))
//            //System.out.println("new" + "boolean" + ctx.LSB().getText() + ctx.expression().getText() + ctx.RSB().getText());
//            string.append("new" + "boolean" + ctx.LSB().getText() + ctx.expression().getText() + ctx.RSB().getText());
//        else
//            //System.out.println("new" + ctx.Identifier().getText() + ctx.LSB().getText() + ctx.expression().getText() + ctx.RSB().getText());
//            string.append("new" + ctx.Identifier().getText() + ctx.LSB().getText() + ctx.expression().getText() + ctx.RSB().getText());
    }

    @Override
    public void exitArrayInstantiationExpression(MiniJavaParser.ArrayInstantiationExpressionContext ctx) {
    }

    @Override
    public void enterPowExpression(MiniJavaParser.PowExpressionContext ctx) {
//        string.append(ctx.expression() + "^" + ctx.expression());
    }

    @Override
    public void exitPowExpression(MiniJavaParser.PowExpressionContext ctx) {
//        string.append(";");
    }

    @Override
    public void enterIdentifierExpression(MiniJavaParser.IdentifierExpressionContext ctx) {
//        string.append(ctx.identifierExpressionName);
    }

    @Override
    public void exitIdentifierExpression(MiniJavaParser.IdentifierExpressionContext ctx) {
    }

    @Override
    public void enterMethodCallExpression(MiniJavaParser.MethodCallExpressionContext ctx) {
        //System.out.println(ctx.expression() + "." + ctx.expressionName + ctx.LP().getText());
//        string.append(ctx.expression() + "." + ctx.expressionName + ctx.LP().getText());
        //???????????????????????????????????????????????????????????????????????????????????????????????????
    }

    @Override
    public void exitMethodCallExpression(MiniJavaParser.MethodCallExpressionContext ctx) {
    }

    @Override
    public void enterNotExpression(MiniJavaParser.NotExpressionContext ctx) {
//        if (ctx.getText().contains("<>")) {
//            string.append(ctx.getText().replaceAll("<>","!"));
////            string.append("! " + ctx.expression().getText());
//        }
    }

    @Override
    public void exitNotExpression(MiniJavaParser.NotExpressionContext ctx) {

    }

    @Override
    public void enterBooleanLitExpression(MiniJavaParser.BooleanLitExpressionContext ctx) {
//        string.append(ctx.BooleanLiteral());
    }

    @Override
    public void exitBooleanLitExpression(MiniJavaParser.BooleanLitExpressionContext ctx) {
        ///?????????????????
    }

    @Override
    public void enterParenExpression(MiniJavaParser.ParenExpressionContext ctx) {

    }

    @Override
    public void exitParenExpression(MiniJavaParser.ParenExpressionContext ctx) {

    }

    @Override
    public void enterIntLitExpression(MiniJavaParser.IntLitExpressionContext ctx) {
//        string.append(ctx.IntegerLiteral());
    }

    @Override
    public void exitIntLitExpression(MiniJavaParser.IntLitExpressionContext ctx) {

    }

    @Override
    public void enterStringLitExpression(MiniJavaParser.StringLitExpressionContext ctx) {
        result.append(ctx.String());
    }

    @Override
    public void exitStringLitExpression(MiniJavaParser.StringLitExpressionContext ctx) {

    }

    @Override
    public void enterNullLitExpression(MiniJavaParser.NullLitExpressionContext ctx) {
//        string.append(ctx.NullLiteral());
    }

    @Override
    public void exitNullLitExpression(MiniJavaParser.NullLitExpressionContext ctx) {

    }

    @Override
    public void enterAndExpression(MiniJavaParser.AndExpressionContext ctx) {
//        String s = ctx.getText();
//        String[] s2 = ctx.AND().getText().split(" ", 3);
//        if (s.contains("&&")) {
//            string.append(s2.length);
//        }
    }

    @Override
    public void exitAndExpression(MiniJavaParser.AndExpressionContext ctx) {

    }

    @Override
    public void enterArrayAccessExpression(MiniJavaParser.ArrayAccessExpressionContext ctx) {
        //System.out.println(ctx.expression() + ctx.LSB().getText() + ctx.index.getText() + "=" + ctx.expression() + ctx.RSB().getText());
//        string.append(ctx.expression() + ctx.LSB().getText() + ctx.index.getText() + "=" + ctx.expression() + ctx.RSB().getText());
    }

    @Override
    public void exitArrayAccessExpression(MiniJavaParser.ArrayAccessExpressionContext ctx) {

    }

    @Override
    public void enterAddExpression(MiniJavaParser.AddExpressionContext ctx) {
//        string.append(ctx.expression() + "+" + ctx.expression());
    }

    @Override
    public void exitAddExpression(MiniJavaParser.AddExpressionContext ctx) {
//        string.append(";");
    }

    @Override
    public void enterThisExpression(MiniJavaParser.ThisExpressionContext ctx) {
//        string.append("this");
    }

    @Override
    public void exitThisExpression(MiniJavaParser.ThisExpressionContext ctx) {

    }

    @Override
    public void enterFieldCallExpression(MiniJavaParser.FieldCallExpressionContext ctx) {
//        string.append(ctx.expression().getText() + "." + ctx.fieldCallExpressionName.getText());

    }

    @Override
    public void exitFieldCallExpression(MiniJavaParser.FieldCallExpressionContext ctx) {

    }

    @Override
    public void enterArrayLengthExpression(MiniJavaParser.ArrayLengthExpressionContext ctx) {
        //System.out.println(ctx.expression().getText() + ctx.DOTLENGTH().getText());
//        string.append(ctx.expression().getText() + ctx.DOTLENGTH().getText());
    }

    @Override
    public void exitArrayLengthExpression(MiniJavaParser.ArrayLengthExpressionContext ctx) {

    }

    @Override
    public void enterIntarrayInstantiationExpression(MiniJavaParser.IntarrayInstantiationExpressionContext ctx) {

//        System.out.println("new" + "int" + );
//        String s = ctx.getText();
//        if(s.contains("number")) {
//            string.append("new" + "int" + )
//        }
    }

    @Override
    public void exitIntarrayInstantiationExpression(MiniJavaParser.IntarrayInstantiationExpressionContext ctx) {
//        string.append("{" + ctx.IntegerLiteral());
    }

    @Override
    public void enterSubExpression(MiniJavaParser.SubExpressionContext ctx) {
//        string.append(ctx.expression() + "-" + ctx.expression());
    }

    @Override
    public void exitSubExpression(MiniJavaParser.SubExpressionContext ctx) {

//        string.append(";");
    }

    @Override
    public void enterMulExpression(MiniJavaParser.MulExpressionContext ctx) {
//        string.append(ctx.expression() + "*" + ctx.expression());
    }

    @Override
    public void exitMulExpression(MiniJavaParser.MulExpressionContext ctx) {

//        string.append(";");
    }

    @Override
    public void visitTerminal(TerminalNode terminalNode) {

    }

    @Override
    public void visitErrorNode(ErrorNode errorNode) {

    }

    @Override
    public void enterEveryRule(ParserRuleContext parserRuleContext) {

    }

    @Override
    public void exitEveryRule(ParserRuleContext parserRuleContext) {

    }
}
