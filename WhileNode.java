
public class WhileNode extends StatementNode{
	
	private TokenType token;
	private Node condition;
	private BlockNode statements;
	
	public WhileNode(Node condition, BlockNode statements) {
		token = TokenType.WHILE;
		this.condition = condition;
		this.statements = statements;
	}
	
	public Node getCondition() {
		return condition;
	}
	
	public BlockNode getStatements() {
		return statements;
	}
	
	@Override
	public String toString() {
		return token + "Condition: " + condition + " Statement:" + statements + "\n";
	}
	
}
