
public class DoWhileNode extends StatementNode{
	private TokenType token;
	private Node condition;
	private BlockNode statements;
	
	public DoWhileNode(Node condition, BlockNode statements) {
		token = TokenType.DO;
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
		return token + " Statement:" + statements + TokenType.WHILE + " Condition: " + condition + "\n";
	}
}
