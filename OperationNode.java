import java.util.Optional;

enum Operations {EQUAL, N_EQUAL, L_THAN, L_EQUAL, G_THAN, G_EQUAL, AND, OR, NOT, MATCH, N_MATCH, DOLLAR, PRE_INC, 
				POST_INC, PRE_DEC, POST_DEC, UNARY_POS, UNARY_NEG, IN, EXP, ADD, SUB, MULT, DIV, MOD, CONCAT,
				EXP_ASSIGN, MOD_ASSIGN, MULT_ASSIGN, DIV_ASSIGN, ADD_ASSIGN,SUB_ASSIGN, ASSIGN}

public class OperationNode extends Node{
	private Node left;
	private Optional<Node> right;
	private Operations operation;
	
	public OperationNode(Node left, Operations operation) {
		this.left = left;
		this.operation = operation;
	}
	
	public OperationNode(Node left, Operations operation, Optional<Node> right) {
		this.left = left;
		this.operation = operation;
		this.right = right;
	}
	
	
	public OperationNode(Node left,Optional<Node> right ) {
		this.left = left;
		this.right = right;
		
		String rightString = right.get().toString();
		
		for (Operations op: operation.values()) {
			if (op.toString().equals( rightString.substring(0, rightString.indexOf(" ")) ) ) {
				operation = op;
				break;
			}
		}
	}
	
	
	public Node getLeft() {
		return left;
	}
	
	public Operations getOperation() {
		return operation;
	}
	
	public Optional<Node> getRight() {
		return right;
	}

	@Override 
	public String toString() {
		String leftString = "";
		String rightString = "";
		
		if (left.toString().contains(" ")) {
		//If the left node's string contains a space, a new string will be formed else the same string is used
			if (left.toString().lastIndexOf("Variable") == left.toString().indexOf("Variable") && !left.toString().contains("Value")) {
				leftString = "(" + left.toString() + ")";
			}
			else if (left.toString().lastIndexOf("Value") == left.toString().indexOf("Value") && !left.toString().contains("Variable")) {
				leftString = "(" + left.toString() + ")";
			}
			else {
				leftString = "(" + left.toString().substring(0, left.toString().indexOf(" ")) + " " 
						+ operation.toString() + " " + left.toString().substring(left.toString().indexOf(" ") + 1, left.toString().length() ) + ")";
			}
		}
		else {
			leftString = left.toString();
		}
		
		
		if (right != null) {
		//Checks if the right node is null, if it is it doesn't print the right node
			
			if (right.toString().contains(" ")) {
			//If the left node's string contains a space, a new string will be formed else the same string is used
				if (right.toString().lastIndexOf("Variable") == right.toString().indexOf("Variable") && !right.toString().contains("Value")) {
					rightString = "(" + right.toString() + ")";
				}
				else if (right.toString().lastIndexOf("Value") == right.toString().indexOf("Value") && !right.toString().contains("Variable")) {
					rightString = "(" + right.toString() + ")";
				}
				else {
					rightString = "(" + right.toString().substring(9, right.toString().indexOf(" ")) + " " 
							 + operation.toString() + " " 
							 + right.toString().substring(right.toString().indexOf(" ") + 1, right.toString().length()-1) + ")";
				}
			}
			else {
				rightString = right.get().toString();
			}
			
			if (operation != null) {
			//Checks if operation is null and enters it in the string if it isn't
				return "Left:"  + leftString + " " + operation.toString() + "\n" + "Right:" + rightString;
			}
			return "Left:" + leftString + "Right:" + rightString;
		}
		else {
			
			if (operation != null) {
				return "Left:" + leftString + " " + operation.toString() +"\n";
			}
			return "Left:" + leftString + "\n";
		}
		
	}
}
