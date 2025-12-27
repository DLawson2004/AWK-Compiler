import java.util.LinkedList;

public class FunctionDefinitionNode extends Node{
	private Token functionName;
	private LinkedList<Token> parameters;
	private LinkedList<StatementNode> statementNode;
	private LinkedList<Node> parameterNodes;
	
	public FunctionDefinitionNode(Token functionName, LinkedList parameters, LinkedList statementNode) {
		this.functionName = functionName;
		this.parameters = parameters;
		this.statementNode = statementNode;
	}

	public FunctionDefinitionNode() {}
	
	
	public void addParameterNodes(LinkedList<Node> parameterNodes) {
		this.parameterNodes = parameterNodes;
	}
	
	public Token getFunctionName() {
		return functionName;
	}
	
	public LinkedList<Token> getParameters() {
		return parameters;
	}
	
	public LinkedList<Node> getParameterNodes() {
		return parameterNodes;
	}
	
	
	public LinkedList<StatementNode> getStatementNode() {
		return statementNode;
	}
	
	@Override
	public String toString() {
		if (!statementNode.isEmpty()) {
		return (functionName + " " + parameters + " " + statementNode + " ");
		}
		return functionName + " " + parameters + " ";
	}
}
