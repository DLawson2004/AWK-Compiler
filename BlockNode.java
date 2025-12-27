import java.util.LinkedList;
import java.util.Optional;

public class BlockNode extends Node {
	private LinkedList <StatementNode> statementNode;
	private Optional <StatementNode> condition;
	
	public BlockNode(LinkedList statementNode) {
		this.statementNode = statementNode;
		this.condition = Optional.empty();
	}
	
	
	public LinkedList<StatementNode> getStatements() {
		return statementNode;
	}
	
	public Optional<StatementNode> getCondition() {
		return condition;
	}
	
	@Override
	public String toString() {
		return ("Statements: " + statementNode + " and Condition: " + condition);
	}
	
	
}
