import java.util.HashMap;

public class InterpreterArrayDataType extends InterpreterDataType{
	private HashMap<String,InterpreterDataType> IADTMap;
	
	public InterpreterArrayDataType() {
		IADTMap = new HashMap<String,InterpreterDataType>();
	}
	
	public void addIDT(String value, InterpreterDataType parameter) {
		IADTMap.put(value, parameter);
	}
	
	public HashMap<String,InterpreterDataType> getMap() {
		return IADTMap;
	}
	
	public String toString() {
		return IADTMap.toString();
	}
}
