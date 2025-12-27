
public class ForNode extends StatementNode{
	private TokenType token;
	private Node initialization;
	private Node condition;
	private Node increment;
	private BlockNode statements;
	
	public ForNode(Node initialization, Node condition, Node increment, BlockNode statements) {
		token = TokenType.FOR;
		this.initialization = initialization;
		this.condition = condition;
		this.increment = increment;
		this.statements = statements;
	}
	
	public Node getInitial() {
		return initialization;
	}
	
	public Node getCondition() {
		return condition;
	}
	
	public Node getIncrement() {
		return increment;
	}
	
	public BlockNode getStatements() {
		return statements;
	}
	
	@Override
	public String toString() {
		return token + " Initialization: " + initialization + " Condition: " + condition 
			   + " Increment: " + increment + " Statement:" + statements + "\n";
	}
}
