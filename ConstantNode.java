
public class ConstantNode extends Node{
	private String value;
	private boolean mixCheck = false;
	
	public ConstantNode(String value) {
		this.value = value;
	}
	
	public ConstantNode addVarNode(String nodeString) {	
		return new ConstantNode(nodeString);
	}
	
	public String getValue() {
		return value;
	}
	
	@Override
	public String toString() {
		if (value.contains(" ")) {
			return ("Value:" + value.substring(0, value.indexOf(" ")) + " " + value.substring(value.indexOf(" ") + 1));
		}
		else if (value.contains("Value:")  ) {
			
			if (value.substring(0,value.indexOf(":")).equals("Value:") ) {
				return value;
			}
		}
		
		return "Value:" + value ;
	}
	
}
