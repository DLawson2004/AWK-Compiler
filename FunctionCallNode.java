import java.util.LinkedList;

public class FunctionCallNode extends StatementNode{
	private Token token;
	private LinkedList<Node> parameters;
	
	
	public FunctionCallNode(Token token, LinkedList<Node> parameters) {
		this.token = token;
		this.parameters = parameters;
	}
	
	
	public Token getToken() {
		return token;
	}
	
	public LinkedList<Node> getParameters() {
		return parameters;
	}
	
	@Override
	public String toString() {
		if (parameters.equals(null)) {
			return token.getValue() + "\n";
		}
		
		return token.getValue() + " (" + parameters.toString() + ")\n";
	}
}
