import java.util.Optional;

public class VariableReferenceNode extends Node{
	private String variableName;
	private Optional<Node> index;
	private boolean mixCheck = false;
	
	public VariableReferenceNode(String name) {
		variableName = name;
	}
	
	public VariableReferenceNode(String  name, Optional index) {
		variableName = name;
		this.index = index;
	}
	
	public VariableReferenceNode(String  name, boolean check) {
		variableName = name;
		mixCheck = check;
	}
	
	public String getValue() {
		return variableName;
	}
	
	public Optional<Node> getIndex() {
		return index;
	}
	
	@Override
	public String toString() {
		
		if (mixCheck == true) {
			return "(" + variableName + ")";
		}
		
		if (variableName.contains(" ")) {
			return ("Variable:" + variableName.substring(0, variableName.lastIndexOf(" ")) 
				   + " Variable:" + variableName.substring(variableName.lastIndexOf(" ") + 1));
		}
		
		
		if (index == null) {
		//Checks if index is null, if it is the string only returns the variable name
		//else is returns the variable name and index
			return "Variable:" + variableName ;
		}
		else {
			return "Variable:" + variableName + " Index: " + index ; 
		}
	}
}
