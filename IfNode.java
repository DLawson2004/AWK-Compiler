import java.util.LinkedList;

public class IfNode extends StatementNode{
	private LinkedList<Node> conditionList;
	private LinkedList<BlockNode> statementList;
	
	public IfNode() {
		conditionList = new LinkedList<Node>();
		statementList = new LinkedList<BlockNode>();
	}
	
	public LinkedList<Node> getConditions() {
		return conditionList;
	}
	
	public LinkedList<BlockNode> getStatements() {
		return statementList;
	}
	
	public void addConditions(Node condition) {
		conditionList.add(condition);
	}
	
	public void addstatements(BlockNode statement) {
		statementList.add(statement);
	}
	
	public String toString() {
		return "Conditions:" + conditionList.toString() + "\n" + "Statements:" + statementList.toString();
	}
}
