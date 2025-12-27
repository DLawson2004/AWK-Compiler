import java.util.HashMap;
import java.util.LinkedList;
import java.util.function.Function;

public class BuiltInFunctionDefinitionNode extends FunctionDefinitionNode{
	private boolean variadic;
	private Function<HashMap<String,InterpreterDataType>, String> execute;
	
	public BuiltInFunctionDefinitionNode(Function<HashMap<String,InterpreterDataType>, String> execute, boolean variadic) {
		this.execute = execute;
		this.variadic = variadic;
	}
	
	public boolean getVariadic() {
		return variadic;
	}
	
	public String FunctionExecute(HashMap<String, InterpreterDataType> parameters) {
		return execute.apply(parameters);
	}
	
	public String toString() {
		return execute.toString();
	}
	
	
}
