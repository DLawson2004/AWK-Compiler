enum returnEnum {NONE, CONTINUE, BREAK, RETURN}

public class ReturnType {
	private returnEnum condition;
	private String string;
	
	public ReturnType(returnEnum condition) {
		this.condition = condition;
	}
	
	public ReturnType(returnEnum condition, String string) {
		this.condition = condition;
		this.string = string;
	}
	
	public returnEnum getCondition() {
		return condition;
	}
	
	public String toString() {
		if (string.equals(null)) {
			return condition.name();
		}
		else {
			return condition.name() + "(" + string + ")\n";
		}
	}
}