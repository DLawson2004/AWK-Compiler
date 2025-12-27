
public class ForEachNode extends StatementNode{
	private TokenType token;
	private Node condition;
	private BlockNode statements;
	
	public ForEachNode(Node condition, BlockNode statements) {
		token = TokenType.FOR;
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
		return token + " Condition: " + condition + " Statement:" + statements + "\n";
	}
}
