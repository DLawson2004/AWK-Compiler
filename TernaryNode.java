
public class TernaryNode extends Node{
	private Node condition;
	private Node trueCase;
	private Node falseCase;
	
	public TernaryNode(Node condition, Node trueCase, Node falseCase ) {
		this.condition = condition;
		this.trueCase = trueCase;
		this.falseCase = falseCase;
	}
	
	public Node getCondition() {
		return condition;
	}
	
	public Node getTrueCase() {
		return trueCase;
	}
	
	public Node getFalseCase() {
		return falseCase;
	}
	
	@Override
	public String toString() {
		return "Ternary: " + condition + "? " + trueCase + ": " + falseCase + "\n";
	}

}
