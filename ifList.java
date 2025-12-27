
public class ifList {

	public class ifNode extends StatementNode{
		private TokenType token;
		private Node condition;
		private BlockNode caseData;
		private ifNode next;
		
		public ifNode(Node condition, BlockNode caseData) {
			token = TokenType.IF;
			this.condition = condition;
			this.caseData = caseData;
		}
		
		public ifNode(BlockNode caseData) {
			token = TokenType.ELSE;
			this.caseData = caseData;
		}
		
		public ifNode (Node condition, BlockNode caseData, ifNode next) {
			this.condition = condition;
			this.caseData = caseData;
			this.next = next;
		}
		
		
		
		
		
		
		public String toString() {
			if (condition != null) {
				return token + " Condition: " + condition + " Statements: " + caseData; 
			}
			else {
				return token + " Statements: " + caseData;
			}
			
		}
	}
	
	private ifNode head;
	
	public ifList() {
		head = null;
	}
	
	public void add(Node condition, BlockNode statement) {
		var newNode = new ifNode (condition, statement);
		
		if (head ==null) {
			head = newNode;
		}
		
		else {
			ifNode currentNode = head;
			
			while(currentNode.next != null) {
				currentNode = currentNode.next;
			}
			
			currentNode.next = newNode;	
		}	
	}
	
	public void add(BlockNode statement) {
		var newNode = new ifNode (statement);
		
		if (head ==null) {
			head = newNode;
		}
		
		else {
			ifNode currentNode = head;
			
			while(currentNode.next != null) {
				currentNode = currentNode.next;
			}
			
			currentNode.next = newNode;	
		}	
	}
	
	public String toString() {
		String listString = "";
		
		if (head == null) {
			throw new RuntimeException ("If List is empty");
		}
		else {
			ifNode current = head;
			while (current.next != null) {
				listString += current.toString();
				current = current.next;
			}
		}
		
		return listString;	
	}
	
}
