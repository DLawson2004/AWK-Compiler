
public class DeleteNode extends StatementNode{
	private TokenType token;
	private Node parameter;
	
	public DeleteNode(Node parameter) {
		token = TokenType.DELETE;
		this.parameter = parameter;
	}
	
	public Node getParameter() {
		return parameter;
	}
	
	
	
	@Override
	public String toString() {
		return token + " (" + parameter + ")\n";
	}
}
