
public class OtherStatementNode extends StatementNode{
	private Node node;
	
	public OtherStatementNode(Node node) {
		this.node = node;
	}
	
	
	public Node getNode() {
		return node;
	}
	
	public String toString() {
		return node.toString();
	}
}
