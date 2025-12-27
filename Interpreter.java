import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.function.Function;
import java.util.regex.Pattern;

public class Interpreter {
	private HashMap<String,InterpreterDataType> GlobalVarMap;
	private HashMap<String,InterpreterDataType> localVariables;
	private HashMap<String, FunctionDefinitionNode> FDNMap;
	LineManager lineHandler;
	List<String> AllLines;
	
	public class LineManager{
		private List<String> stringList;
		private int NF;
		private int NR;
		private int FNR;
		
		public LineManager(List<String> stringList) {
			this.stringList = stringList;
			NF = 0;
			NR = 0;
			FNR = 0;
			
		}
		
		public boolean SplitAndAssign(List<String> stringList) {
		//This method splits each string at a space and increments the number of fields, records and file number of records
			if (!stringList.isEmpty()) {
				String line = stringList.get(0);
				String fields[] = line.split(FS.toString());
				var $0 = new InterpreterDataType(line);
				GlobalVarMap.put(line, $0);
				
				for (int i = 1; i < fields.length;i++) {
					var $i = new InterpreterDataType(fields[i-1]);
					GlobalVarMap.put(fields[i-1], $i);
				}
				
				NF = fields.length;
				NR++;
				FNR++;
				
				return true;
			}
			
			return false;
		}	
	}
	
	private InterpreterDataType FILENAME,FS,OFMT,ORS;
	
	public Interpreter(ProgramNode pNode, Path file ) throws IOException {
		if (file != null) {
			AllLines = Files.readAllLines(file);
			lineHandler = new LineManager(AllLines);
		}
		else {
			lineHandler = new LineManager(AllLines);
		}
		
		FILENAME = new InterpreterDataType(file.getFileName().toString());
		FS = new InterpreterDataType(" ");
		OFMT = new InterpreterDataType("%.6g");
		ORS = new InterpreterDataType("\n");
		
		GlobalVarMap = new HashMap<String,InterpreterDataType>();
		FDNMap = new HashMap<String, FunctionDefinitionNode>();
		
		
		GlobalVarMap.put(file.getFileName().toString(), FILENAME);
		GlobalVarMap.put(" ", FS);
		GlobalVarMap.put("%.6g", OFMT);
		GlobalVarMap.put("\n", ORS);
		populateFDNMap(pNode);
	}
	
	public void populateFDNMap(ProgramNode pNode) {
	//This method populates the FDN Hashmap with the functions from the programNode and the Built In functions
		var functionList = pNode.getFunctionList();
		
		for (int i = 0; i < functionList.size(); i++) {
			
			FDNMap.put(functionList.get(i).getFunctionName().toString(), functionList.get(i));
		}
		
		
		BuiltInFunctionDefinitionNode printNode = null;
		BuiltInFunctionDefinitionNode printfNode = null;
		BuiltInFunctionDefinitionNode getLineNode = null;
		BuiltInFunctionDefinitionNode nextNode = null;
		BuiltInFunctionDefinitionNode gsubNode= null;
		BuiltInFunctionDefinitionNode indexNode = null;
		BuiltInFunctionDefinitionNode lengthNode = null;
		BuiltInFunctionDefinitionNode matchNode = null;
		BuiltInFunctionDefinitionNode splitNode = null;
		BuiltInFunctionDefinitionNode subNode = null;
		BuiltInFunctionDefinitionNode substrNode = null;
		BuiltInFunctionDefinitionNode toLowerNode = null;
		BuiltInFunctionDefinitionNode toUpperNode = null;
		
		
		Function<HashMap<String,InterpreterDataType>, String> print = (parameters) -> {
		//Making the function for the print built in function
			String output = "";
			
			for (InterpreterDataType IDT : parameters.values()   ) {
				output += IDT.getValue();
			}
			
			output = output.substring(1, output.length() - 1);
			System.out.println(output);
			return "";
			
		}; 
		
		Function<HashMap<String,InterpreterDataType>, String> printf = (parameters) -> {
		//Making the function for the printf built in function
			String output = "";
			
			if (parameters.get("variadic").equals("\n") ) {
				System.out.println();
				return "";
			}
			
			
			
			for (InterpreterDataType IDT : parameters.values()   ) {
				output += IDT.getValue();
			}
			
			
			String value = output.substring(output.indexOf("\""));
			
			output = output.substring(1, output.indexOf("\" "));
		
			if (value.contains("Variable:")) {
				value = value.substring(value.indexOf("le:") + 3 );
			}
			else if (value.contains("Value:")) {
				value = value.substring(value.indexOf("le:") + 3 );
			}
			
			int count = 0;
			
			for (char c: localVariables.get(value).getValue().toCharArray() ) {
				if (!Character.isDigit(c)) {
					break;
				}
				
				if (count == value.length() - 1) {
					
					var outputValue = Float.valueOf( localVariables.get(value).getValue() );
					
					output = output.replaceAll("%d", "%.2f");
					
					var outputSplit = output.split("\n");
					
					String newOutput = null;
					
					for (String string: outputSplit) {
						
						if (string.equals(outputSplit[0])) {
							newOutput = string.substring(0, string.indexOf('\\') ) + "\n";
						}
						else {
							newOutput += string + "\n";
						}
					}
					
					System.out.printf(newOutput , outputValue);
				}
				count++;
			}
			
			
			//System.out.printf(output, localVariables.get(value).getValue());
			return "";
			
		};
		
		Function<HashMap<String,InterpreterDataType>, String> getline = (parameters) -> {
		//Making the function for the getline built in function
			if (lineHandler.SplitAndAssign(AllLines) == true) {
				return "1";
			}
			return "0";
		};
		
		Function<HashMap<String,InterpreterDataType>, String> next = (parameters) -> {
		//Making the function for the next built in function
			lineHandler.SplitAndAssign(AllLines);
			return "";
		};
		
		Function<HashMap<String,InterpreterDataType>, String> gsub = (parameters) -> {
		//Making the function for the gsub built in function
			String word = parameters.get("word").toString();
			String replacement =  parameters.get("replacement").toString();
			
			int count = 0;
			
			for (int k = 0; k < AllLines.size();k++ ) {
			//Checks through each line in the file
				String line = AllLines.get(k);
				int index1, index2;
				
				index1 = line.indexOf(word);
				index2 = line.lastIndexOf(word);
				
				if (index1 >= 0) {
				//Checking t osee if there is an index in the line or not
					if (index2 != index1) {
						while (index1 != index2) {
						//Loops through the string to see how many instances of that word value is there
							count++;
							index1 = line.indexOf(word, index1 + word.length());	
						}
					}
					else {
						count++;
					}
				}
				
			}
			
			for (int a = 0; a < AllLines.size(); a++) {
			//Replaces each word in each line of the file
				String line = AllLines.get(a);
				line.replaceAll(word, replacement);
				AllLines.set(a, line);
			}
			
			return String.valueOf(count);
		};
		
		Function<HashMap<String,InterpreterDataType>, String> index = (parameters) -> {
		//Making the function for the index built in function
			String string = parameters.get("string").toString();
			String substring = parameters.get("substring").toString();
			return String.valueOf(string.indexOf(substring));
		};
		
		Function<HashMap<String,InterpreterDataType>, String> length = (parameter) -> {
		//Making the function for the length built in function
			return String.valueOf(parameter.get("string").toString().length());	
		};
		
		Function<HashMap<String,InterpreterDataType>, String> match = (parameter) -> {
		//Making the function for the match built in function
			String string = parameter.get("string").toString();
			String expression = parameter.get("expression").toString();
			
			if (string.indexOf(expression) >= 0) {
				return String.valueOf(string.indexOf(expression) + 1);
			}
			
			return "0";
		};
		
		Function<HashMap<String,InterpreterDataType>, String> split = (parameter) -> {
		//Making the function for the split built in function
			String string = parameter.get("string").toString();
			String splitter = parameter.get("splitter").toString();
			String stringArray[], splitterArray[];
			
			stringArray = string.split(splitter);
			splitterArray = new String[stringArray.length - 1];
			
			for (int i = 0; i < stringArray.length - 1; i++) {
				splitterArray[i] = splitter;
			}
			
			return String.valueOf(stringArray.length);
		};
		
		Function<HashMap<String,InterpreterDataType>, String> sub = (parameter) -> {
		//Making the function for the sub built in function
			String word = parameter.get("word").toString();
			String replacement = parameter.get("replacement").toString();
			String string = parameter.get("string").toString();
			
			if (string.indexOf(word) >= 0 ) {
				string.replaceFirst(word, replacement);
				return "1";
			}
			
			return "0";
		};
		
		Function<HashMap<String,InterpreterDataType>, String> substr = (parameter) -> {
		//Making the function for the substr built in function
			String string = parameter.get("string").toString();
			int stringIndex = Integer.parseInt(parameter.get("index").toString());
			int substrLength =Integer.parseInt(parameter.get("length").toString());
			
			String substring = string.substring(stringIndex);
			substring = substring.substring(0, substrLength);
			return String.valueOf(substring);
		};
		
		Function<HashMap<String,InterpreterDataType>, String> toLower = (parameter) -> {
		//Making the function for the toLower built in function
			return parameter.get("string").toString().toLowerCase();	
		};
		
		Function<HashMap<String,InterpreterDataType>, String> toUpper = (parameter) -> {
		//Making the function for the toUpper built in function
			return parameter.get("string").toString().toUpperCase();	
		};
		
		printNode = new BuiltInFunctionDefinitionNode(print, true);
		printfNode = new BuiltInFunctionDefinitionNode(printf,true);
		getLineNode = new BuiltInFunctionDefinitionNode(getline,false);
		nextNode = new BuiltInFunctionDefinitionNode(next, false);
		gsubNode= new BuiltInFunctionDefinitionNode(gsub,false);
		indexNode = new BuiltInFunctionDefinitionNode(index,false);
		lengthNode = new BuiltInFunctionDefinitionNode(length,false);
		matchNode = new BuiltInFunctionDefinitionNode(match,false);
		splitNode = new BuiltInFunctionDefinitionNode(split,false);
		subNode = new BuiltInFunctionDefinitionNode(sub,false);
		substrNode = new BuiltInFunctionDefinitionNode(substr,false);
		toLowerNode = new BuiltInFunctionDefinitionNode(toLower,false);
		toUpperNode = new BuiltInFunctionDefinitionNode(toUpper,false);
		
		
		
		
		FDNMap.put("print", printNode);
		FDNMap.put("printf", printfNode);
		FDNMap.put("getline", getLineNode);
		FDNMap.put("next", nextNode);
		FDNMap.put("gsub", gsubNode);
		FDNMap.put("index", indexNode);
		FDNMap.put("length", lengthNode);
		FDNMap.put("match", matchNode);
		FDNMap.put("split", splitNode);
		FDNMap.put("sub", subNode);
		FDNMap.put("substr", substrNode);
		FDNMap.put("toLower", toLowerNode);
		FDNMap.put("toUpper", toUpperNode);
		
	}
	
	public FunctionDefinitionNode getFDN(String key) {
		return FDNMap.get(key);
	}
	
	public InterpreterDataType getIDT (Node node, HashMap<String, InterpreterDataType> localVariables) {
		InterpreterDataType result = null;
		
		if (node instanceof OtherStatementNode) {
			node = ((OtherStatementNode) node).getNode();
		}
		
		if (node instanceof AssignmentNode) {
		//Checks if the name of the class is AssignmentNode, if it is, it makes a string from what's returned
		//from the getAssignmentNode method and sets result as a new InterpreterDataType with the string as the value
			String Astring = getAssignmentNode(node, localVariables);
			result = new InterpreterDataType(Astring);
		}
		
		else if (node instanceof ConstantNode) {
		//Checks if the name of the class is ConstantNode, if it is, it casts the node to a ConstatnNode and
		// makes result a new InterpreterDataType with the ConstantNode's value
			ConstantNode Cnode = (ConstantNode) node;
			result = new InterpreterDataType(Cnode.getValue());
		}
		
		else if (node instanceof FunctionCallNode) {
		//Checks if the name of the class is FunctionCallNode, if it is, it makes a string from what's returned
		//from the get FunctionCallNode method and sets result as a new InterpreterDataType with the string as the value
			var FCnode = (FunctionCallNode) node;
			String RFCresult = RunFunctionCall(FCnode, localVariables);
			result = new InterpreterDataType(RFCresult);
		}
		
		else if (node instanceof PatternNode) {
		//Checks if the name of the class is PatternNode, if it is, it throws a error
			throw new RuntimeException("A pattern cannot be passed to a function or assignment");
		}
		
		else if (node instanceof TernaryNode) {
		//Checks if the name of the class is TernaryNode, if it is, it runs getIDT on the condition of the TernaryNode
		//If the condition is true, getIDT is run for the trueCase of the TernaryNode and result makes a new InterpreterDataType 
		//with the result from the GetIDT's string. If the condition is false, the falseCase is received and result uses that data 
		//to make a new InterpreterDataType
			
			var Tnode = (TernaryNode) node;
			var condition = getIDT(Tnode.getCondition(), localVariables);
			
			if (condition.toString().equals("true")) {
				var trueCase = getIDT(Tnode.getTrueCase(), localVariables);
				result = new InterpreterDataType(trueCase.toString());
			}
			else {
				var falseCase = getIDT(Tnode.getFalseCase(), localVariables);
				result = new InterpreterDataType(falseCase.toString());
			}
		}
		
		else if (node instanceof VariableReferenceNode) {
		//Checks if the name of the class is VariableReferenceNode, if it is, it makes a string from what's returned
		//from the getVariableReferenceNode method and sets result as a new InterpreterDataType with the string as the value
			String VRNString = getVariableReferenceNode(node, localVariables);
			result = new InterpreterDataType(VRNString);
		}
		
		else if (node instanceof OperationNode) {
		//Checks if the name of the class is OperationNode, if it is, it makes a string from what's returned
		//from the getOperationNode method and sets result as a new InterpreterDataType with the string as the value
			String OString = getOperationNode(node, localVariables);
			result = new InterpreterDataType(OString);
		}

		this.localVariables = localVariables;
		return result;
	}
	
	public String getAssignmentNode(Node node, HashMap<String, InterpreterDataType> localVariables) {
	//This method  checks if the node's Target is a VariableReferenceNode or an OperationNode with the Dollar operation type.
	//If it is, it runs getIDT on the right side of the AssingmentNode and returns the string
		AssignmentNode Anode = (AssignmentNode) node;
		VariableReferenceNode VRNnode = null;
		String result = null;
		
		String vrn = "VariableReferenceNode";
		String on = "OperationNode";
		
		if (Anode.getTarget() instanceof VariableReferenceNode) {
			VRNnode = (VariableReferenceNode) Anode.getTarget();
			result = getIDT(Anode.getExpression(), localVariables).toString();
			localVariables.replace(VRNnode.getValue(), new InterpreterDataType(result));
			
		}
		else if (Anode.getTarget().getClass().getName().equals(on)) {
			OperationNode Onode = (OperationNode) Anode.getTarget();
			
			if (Onode.getOperation().equals(Operations.DOLLAR)) {
				var Leftnode = Onode.getLeft();
			}
			result = getIDT(Anode.getExpression(), localVariables).toString();
		}
		
		return result;
	}
	
	public String RunFunctionCall(FunctionCallNode FCnode, HashMap<String, InterpreterDataType> localVariables) {	
		
		var functionName = FCnode.getToken().toString();
		FunctionDefinitionNode function = null;
		//String RCFreturn = null;
		
		if (FDNMap.containsKey(functionName.substring(1, functionName.indexOf(")")).toLowerCase()) ||
			FDNMap.containsKey(functionName)) {
			for (String name: FDNMap.keySet()) {
			
				if (name.equals(functionName.substring(1, functionName.indexOf(")")).toLowerCase()) || name.equals(functionName)) {
					function = FDNMap.get(name);
					break;
				}
			}
		}
		
		if (function instanceof BuiltInFunctionDefinitionNode) {
			function.addParameterNodes(FCnode.getParameters());
			
		}
		else {
			var ParameterList = FCnode.getParameters().get(0);
			var ParameterSplit = ParameterList.toString().split("Value:");
			
			if (ParameterSplit.length !=  function.getParameters().size()) {
				throw new RuntimeException("There isn't the same number of parameters.");
			}
		}
		
		var parameterMap = new HashMap<String, InterpreterDataType>();
		int count = 0;
		
		if (function instanceof BuiltInFunctionDefinitionNode && ((BuiltInFunctionDefinitionNode) function).getVariadic() == true) {
		
			for (Node parameterNodes: FCnode.getParameters()) {
				
				if (count == FCnode.getParameters().size() - 1) {
					var lastParameter = new InterpreterArrayDataType();
					int arrayCount = 0;
					
					lastParameter.addIDT( String.valueOf(arrayCount), getIDT(parameterNodes, localVariables));
					parameterMap.put("variadic", lastParameter.getMap().get(String.valueOf(arrayCount)));
				}
				
				else {
					parameterMap.put(String.valueOf(count), getIDT(parameterNodes, localVariables) );
				}
				
				count++;
				
			}
		}
		
		else if (function instanceof BuiltInFunctionDefinitionNode) {
			for (Node parameterNodes: FCnode.getParameters()) {
				//var string = function.getParameters().get(count).toString();
				parameterMap.put(String.valueOf(count), getIDT(parameterNodes, localVariables) );
				count++;
			}
		}
		
		else {
			
			var ParameterNodeList = FCnode.getParameters().get(0).toString().split(" ");
			count = 0;
			for (String string : ParameterNodeList) {
				var Cnode = new ConstantNode(string);
				parameterMap.put(String.valueOf(count), getIDT(Cnode, localVariables) );
				count++;
			}			
		}
		
		if (function.getClass().getName().equals("BuiltInFunctionDefinitionNode") ) {
			var builtIn = (BuiltInFunctionDefinitionNode) function;
			builtIn.FunctionExecute(parameterMap);
		}
		
		else {
			InterpretListOfStatements(function.getStatementNode(), parameterMap).toString();
		}
		
		return "";
	}
		
	public String getVariableReferenceNode(Node node, HashMap<String, InterpreterDataType> localVariables) {
		//This method casts the node as a VariableReferenceNode and checks if the index of the node is null. 
		//If it is, the Glabal Variable Map  or the local variable map is searched for the value of the node, 
		//then the value is returned. If the index isn't null, the local variable map's keyset is checked to see 
		//if the index is in the Hashmap. If it is, the class is checked to see if it an InterpreterArrayDataType. 
		//If Isn't then an error is thrown, but if it is, then the value is returned.
		
		var VRNnode = (VariableReferenceNode) node;
		
		if (VRNnode.getIndex() == null) {
			var variable = new InterpreterDataType(VRNnode.getValue());
			
			if (GlobalVarMap.containsValue(variable)) {

				for (InterpreterDataType IDT: GlobalVarMap.values()) {
				//Checks to see if any of the InterpreterDataTypes in the Global Variable Map 
				//has the same value as the variable InterpreterDataType
					if (IDT.toString().equals(variable.toString())) {
						return variable.toString();
					}
				}
			} 
			else if (localVariables.containsValue(variable)) {
				for (InterpreterDataType IDT: localVariables.values()) {
				//Checks to see if any of the InterpreterDataTypes in the local variable map 
				//has the same value as the variable InterpreterDataType
					if (IDT.toString().equals(variable.toString())) {
						return variable.toString();
					}
				}
			}
			
			else {
				localVariables.put(variable.getValue(), new InterpreterDataType("0"));
				return variable.toString();
			}
			
			
		}
		
		else {
			
			var index = VRNnode.getIndex().get();
			
			for (String string: localVariables.keySet()) {
				if (string.toString().equals(index.toString().substring(9))) {
					
					if (localVariables.get(string).getClass().getName() != "InterpreterArrayDataType") {
						throw new RuntimeException("This is not an InterpreterArrayDataType");
					}
					
					return localVariables.get(string).toString();	
				}
			}
		}
		
		return "";
	}
	
	public String getOperationNode(Node node, HashMap<String, InterpreterDataType> localVariables) {
	//This method casts the node as an OperationNode and checks if the Operation is one of the following 
	//and returns the String from the respective method.
		var Onode = (OperationNode) node;
		Operations sign = Onode.getOperation();
		
		var left = getIDT(Onode.getLeft(), localVariables);
		InterpreterDataType right = null;
		
		if (sign.equals(Operations.ADD) || sign.equals(Operations.ADD_ASSIGN) || sign.equals(Operations.SUB) || sign.equals(Operations.SUB_ASSIGN) 
		   || sign.equals(Operations.EXP) || sign.equals(Operations.EXP_ASSIGN)  || sign.equals(Operations.MULT) || sign.equals(Operations.MULT_ASSIGN) 
		   || sign.equals(Operations.DIV) || sign.equals(Operations.DIV_ASSIGN) || sign.equals(Operations.MOD) || sign.equals(Operations.MOD_ASSIGN)
		   || sign.equals(Operations.ASSIGN)) { 
		//Checks if the sign is one of the following. If it is, it checks if right isn't empty, it get's the 
		//right side of the operationNode and it returns the String from the getMathOperators() method.
			if (!Onode.getRight().isEmpty()) {
				right = getIDT(Onode.getRight().get(),localVariables);
				return getMathOperators(Onode, left, sign, right, localVariables);
			}
		}
		
		else if (sign.equals(Operations.L_THAN) || sign.equals(Operations.L_EQUAL) || sign.equals(Operations.G_THAN) 
				|| sign.equals(Operations.G_EQUAL) || sign.equals(Operations.EQUAL) || sign.equals(Operations.N_EQUAL)) {
		
			if (!Onode.getRight().isEmpty()) {
				right = getIDT(Onode.getRight().get(),localVariables);
				return getRelationalOperators(Onode, left, sign, right);
			}
		}
		
		else if (sign.equals(Operations.AND) || sign.equals(Operations.OR) || sign.equals(Operations.NOT)) {
			
			if (!Onode.getRight().isEmpty()) {
				right = getIDT(Onode.getRight().get(),localVariables);
				return getLogicalOperators(Onode, left, sign, right);
			}
		}
		
		else if (sign.equals(Operations.MATCH) || sign.equals(Operations.N_MATCH)) {
		//Checks if the sign is one of the following. It checks if the right side of 
		//the OperationNode is a PatternNode. If it isn't then an error is thrown, if 
		//it is then it get's the right side of the operationNode and it returns the 
		//String from the getMathOperators() method.
			
			if (!Onode.getRight().get().getClass().getName().equals("PatternNode")) {
				throw new RuntimeException("Should be a patternNode after the sign");
			}
			
			var rightPattern = (PatternNode) Onode.getRight().get();
			right = new InterpreterDataType(rightPattern.getValue());
			return getRegexOperators(Onode, left, sign, right);	
		}
		
		else if (sign.equals(Operations.DOLLAR)) {
			return "$" + left.toString();
		}
		
		else if (sign.equals(Operations.PRE_INC) || sign.equals(Operations.POST_INC) || sign.equals(Operations.PRE_DEC) 
				|| sign.equals(Operations.POST_DEC) || sign.equals(Operations.UNARY_POS) || sign.equals(Operations.UNARY_NEG)) {
			return getMathOperators(Onode, left, sign, right, localVariables);
		}
		
		else if (sign.equals(Operations.CONCAT)) {
			if (!Onode.getRight().isEmpty()) {
				right = getIDT(Onode.getRight().get(),localVariables);
			}
			
			return left.toString() + right.toString();
		}
		
		else if (sign.equals(Operations.IN)) {
		//Checks if the right side of the OperationNode is a VariableReferenceNode. Then is casts 
		//the right side of the Operation Node as a VariableReferenceNode and then checks to see 
		//if the index of the node is null. If it is then an error is thrown, if it isn't then it 
		//returns a string from the getArrayOperator() method.
		
			if (Onode.getRight().get().getClass().getName().equals("VariableReferenceNode")) {
				var VRNnode = (VariableReferenceNode)Onode.getRight().get();
				
				
				if (VRNnode.getIndex() == null) {
					throw new RuntimeException("Right side is not at array");
				}
				right = new InterpreterDataType(VRNnode.getValue());
				return getArrayOperator(Onode, localVariables, left, sign, right);
			}
		}
		
		return "";
	}
	
	public String getMathOperators (OperationNode Onode, InterpreterDataType left, Operations sign, InterpreterDataType right, HashMap<String, InterpreterDataType> localVariables) {
	//This method checks to see which Operation sign the node has. It then does what the case says and returns the value as a string	
		String value1 = null;
		String value2 = null;
		String finalValue = null;
		float number1 = 0.0f;
		float number2 = 0.0f;
		float finalNumber = 0.0f;
		
		int count = 0;
		for (char c: left.getValue().toCharArray()) {
			if (!Character.isDigit(c) ) {
				value1 = left.getValue();
				break;
			}
			
			if (count == left.getValue().length()) {
				number1 = Float.valueOf(left.toString());
			}
			count++;
		}
		
		count = 0;
		for (char c: right.getValue().toCharArray()) {
			if (!Character.isDigit(c) ) {
				value2 = right.getValue();
				break;
			}
			
			if (count == right.getValue().length()-1) {
				number2 = Float.valueOf(right.toString());
			}
			count++;
		}
		
		switch (sign) {
		case ADD,ADD_ASSIGN:
			if (value1 != null && value2 != null) {
				number1 = Float.valueOf( localVariables.get(value1).getValue());
				number2 = Float.valueOf( localVariables.get(value2).getValue());
				finalNumber = number1 + number2;
				return String.valueOf(finalNumber);
			}
			
			else if (value1 != null) {
				number1 = Float.valueOf( localVariables.get(value1).getValue());
				finalNumber = number1 + number2;
				return String.valueOf(finalNumber);
			}
			
			else if (value2 != null) {
				number2 = Float.valueOf( localVariables.get(value2).getValue());
				finalNumber = number1 + number2;
				return String.valueOf(finalNumber);
			}
			else {
				finalNumber = number1 + number2;
				return String.valueOf(finalNumber);
				
			}
		
		case SUB,SUB_ASSIGN:
			if (value1 != null && value2 != null) {
				number1 = Float.valueOf( localVariables.get(value1).getValue());
				number2 = Float.valueOf( localVariables.get(value2).getValue());
				finalNumber = number1 - number2;
				return String.valueOf(finalNumber);
			}
			
			else if (value1 != null) {
				number1 = Float.valueOf( localVariables.get(value1).getValue());
				finalNumber = number1 - number2;
				return String.valueOf(finalNumber);
			}
			
			else if (value2 != null) {
				number2 = Float.valueOf( localVariables.get(value2).getValue());
				finalNumber = number1 - number2;
				return String.valueOf(finalNumber);
			}
			else {
				finalNumber = number1 - number2;
				return String.valueOf(finalNumber);
				
			}
			
		case EXP,EXP_ASSIGN:
			for (int i = 0; i < number2; i++) {
				if (finalNumber == 0.0f) {
					finalNumber = 1.0f;
				}
				
				finalNumber *= number1;
			}
			
			return String.valueOf(finalNumber);
			
		case MULT,MULT_ASSIGN:
			
			if (value1 != null && value2 != null) {
				number1 = Float.valueOf( localVariables.get(value1).getValue());
				number2 = Float.valueOf( localVariables.get(value2).getValue());
				finalNumber = number1 * number2;
				return String.valueOf(finalNumber);
			}
			
			else if (value1 != null) {
				number1 = Float.valueOf( localVariables.get(value1).getValue());
				finalNumber = number1 * number2;
				return String.valueOf(finalNumber);
			}
			
			else if (value2 != null) {
				number2 = Float.valueOf( localVariables.get(value2).getValue());
				finalNumber = number1 * number2;
				return String.valueOf(finalNumber);
			}
			else {
				finalNumber = number1 * number2;
				return String.valueOf(finalNumber);
				
			}
			
		case DIV,DIV_ASSIGN:
			
			if (value1 != null && value2 != null) {
				number1 = Float.valueOf( localVariables.get(value1).getValue());
				number2 = Float.valueOf( localVariables.get(value2).getValue());
				finalNumber = number1 / number2;
				return String.valueOf(finalNumber);
			}
			
			else if (value1 != null) {
				number1 = Float.valueOf( localVariables.get(value1).getValue());
				finalNumber = number1 / number2;
				return String.valueOf(finalNumber);
			}
			
			else if (value2 != null) {
				number2 = Float.valueOf( localVariables.get(value2).getValue());
				finalNumber = number1 / number2;
				return String.valueOf(finalNumber);
			}
			else {
				finalNumber = number1 / number2;
				return String.valueOf(finalNumber);
				
			}
			
		case MOD,MOD_ASSIGN:
			
			if (value1 != null && value2 != null) {
				number1 = Float.valueOf( localVariables.get(value1).getValue());
				number2 = Float.valueOf( localVariables.get(value2).getValue());
				finalNumber = number1 % number2;
				return String.valueOf(finalNumber);
			}
			
			else if (value1 != null) {
				number1 = Float.valueOf( localVariables.get(value1).getValue());
				finalNumber = number1 % number2;
				return String.valueOf(finalNumber);
			}
			
			else if (value2 != null) {
				number2 = Float.valueOf( localVariables.get(value2).getValue());
				finalNumber = number1 % number2;
				return String.valueOf(finalNumber);
			}
			else {
				finalNumber = number1 % number2;
				return String.valueOf(finalNumber);
				
			}
			
		case ASSIGN:
			
			if (value1 != null && value2 != null) {
				number1 = Float.valueOf( localVariables.get(value1).getValue());
				number2 = Float.valueOf( localVariables.get(value2).getValue());
				number1 = number2;
				return String.valueOf(number1);
			}
			
			else if (value1 != null) {
				number1 = Float.valueOf( localVariables.get(value1).getValue());
				number1 = number2;
				return String.valueOf(number1);
			}
			
			else if (value2 != null) {
				number2 = Float.valueOf( localVariables.get(value2).getValue());
				number1 = number2;
				return String.valueOf(number1);
			}
			else {
				number1 = number2;
				return String.valueOf(number1);
				
			}
			
		case PRE_INC:
			if (value1 != null) {
				number1 = Float.valueOf( localVariables.get(value1).getValue());
				++number1;
				return String.valueOf(number1);
			}
			
			else {
				++number1;
				return String.valueOf(number1);
			}
			
		case POST_INC:
			if (value1 != null) {
				number1 = Float.valueOf( localVariables.get(value1).getValue());
				number1++;
				return String.valueOf(number1);
			}
			
			else {
				number1++;
				return String.valueOf(number1);
			}
			
		case PRE_DEC:
			if (value1 != null) {
				number1 = Float.valueOf( localVariables.get(value1).getValue());
				--number1;
				return String.valueOf(number1);
			}
			
			else {
				--number1;
				return String.valueOf(number1);
			}
			
		case POST_DEC:
			if (value1 != null) {
				number1 = Float.valueOf( localVariables.get(value1).getValue());
				number1--;
				return String.valueOf(number1);
			}
			
			else {
				number1--;
				return String.valueOf(number1);
			}
			
		case UNARY_POS:
			if (value1 != null) {
				number1 = Float.valueOf( localVariables.get(value1).getValue());
				number1 = + number1;
				return String.valueOf(number1);
			}
			
			else {
				number1 = + number1;
				return String.valueOf(number1);
			}
			
		case UNARY_NEG:
			if (value1 != null) {
				number1 = Float.valueOf( localVariables.get(value1).getValue());
				number1 = - number1;
				return String.valueOf(number1);
			}
			
			else {
				number1 = - number1;
				return String.valueOf(number1);
			}
		}
		
		return "";
	}
	
	public String getRelationalOperators (OperationNode Onode, InterpreterDataType left, Operations sign, InterpreterDataType right) {
	//This method checks if both sides of the node are ConstantNodes, if they are 2 numbers are made, else two strings are made. 
	//It then does what the case says and returns the value as a string 
		float number1 = 0.0f;
		float number2 = 0.0f;
		String leftString = null;
		String rightString = null;
		String relation = null;
		
		/*
		Node leftNode = Onode.getLeft();
		Node rightNode = Onode.getRight().get();
		while (leftNode instanceof OperationNode && rightNode instanceof OperationNode) {
			var tempNode1 = (OperationNode) leftNode;
			var tempNode2 = (OperationNode) rightNode;
			
			if (tempNode1.getLeft() instanceof ConstantNode && tempNode2.getLeft() instanceof ConstantNode) {
				number1 = Float.valueOf(left.toString());
				number2 = Float.valueOf(right.toString());
				break;
			}
			else if (tempNode1.getLeft() instanceof OperationNode && rightNode instanceof OperationNode) {
				
			}
		}
		*/
		
		if (Onode.getLeft().getClass().getName().equals("ConstantNode") && Onode.getRight().get().getClass().getName().equals("ConstantNode")) {
			number1 = Float.valueOf(left.toString());
			number2 = Float.valueOf(right.toString());
		}
		else {
			leftString = left.getValue();
			rightString = right.getValue();
		}
		
		switch (sign) {
		case L_THAN:
			
			if (number1 != 0.0f && number2 != 0.0f) {
				relation = number1 < number2 ? "true" : "false";
				
			}
			else {
				relation = leftString.compareTo(rightString) < 0 ? "true" : "false";
			}
			
			break;
			
		case L_EQUAL:
			if (number1 != 0.0f && number2 != 0.0f) {
				relation = number1 <= number2 ? "true" : "false";
			}
			else {
				relation = leftString.compareTo(rightString) <= 0 ? "true" : "false";
			}
			break;
			
		case G_THAN:
			if (number1 != 0.0f && number2 != 0.0f) {
				relation = number1 > number2 ? "true" : "false";
			}
			else {
				relation = leftString. compareTo(rightString) > 0 ? "true" : "false";
			}
			break;
			
		case G_EQUAL:
			if (number1 != 0.0f && number2 != 0.0f) {
				relation = number1 >= number2 ? "true" : "false";
			}
			else {
				relation = leftString.compareTo(rightString) >= 0 ? "true" : "false";
			}
			break;
			
		case EQUAL:
			if (number1 != 0.0f && number2 != 0.0f) {
				relation = number1 == number2 ? "true" : "false";
			}
			else {
				relation = leftString.compareTo(rightString) == 0 ? "true" : "false";
			}
			break;
			
		case N_EQUAL:
			if (number1 != 0.0f && number2 != 0.0f) {
				relation = number1 != number2 ? "true" : "false";
			}
			else {
				relation = leftString.compareTo(rightString) != 0 ? "true" : "false";
			}
			break;
		}
		return relation;
	}
	
	public String getLogicalOperators (OperationNode Onode, InterpreterDataType left, Operations sign, InterpreterDataType right) {
	//This method makes a string and checks if both sides of the node are ConstantNodes, if they are 2 numbers are made. If the numbers 
	//are not equal to 0.0f then 'true' is now the string value. If it isn't 2 ConstantNodes, the string's value is now "false". 
		String logical = null;
		
		if (Onode.getLeft().getClass().getName().equals("ConstantNode") && Onode.getRight().get().getClass().getName().equals("ConstantNode")) {
				float number1 = Float.valueOf(left.toString());
				float number2 = Float.valueOf(right.toString());
				
				if (number1 != 0.0f && number2 != 0.0f) {
					logical = "true";
				}
				else {
					logical = "false";
				}
		}
		
		else {
			logical = "false";
		}
		
		return logical;
	}
	
	public String getRegexOperators(OperationNode Onode, InterpreterDataType left, Operations sign, InterpreterDataType right) {
	//This method checks the sign and makes a boolean for the signs. Then the left and right 
	//InterpreterDataType's are checked and the string's value true or false.
		String regex;
		
		if (sign.equals(Operations.MATCH)) {
			var match = Pattern.matches(left.toString(), right.toString());
			regex = String.valueOf(match);
		}
		else {
			var notMatch = !Pattern.matches(left.toString(), right.toString());
			regex = String.valueOf(notMatch);
		}
		
		return regex;
	}
	
	public String getArrayOperator(OperationNode Onode, HashMap<String, InterpreterDataType> localVariables, InterpreterDataType left, Operations sign, InterpreterDataType right) {
	//This method checks if the Global Variable Map or the local variable map contins the right InterpreterDataType's value. 
	//Then an InterpreterArrayDataType is made and the InterpreterArrayDataType is found in either the Global Variable Map or 
	//the local variable map. Then the InterpreterArrayDatatType is chekced to see if the left's value is in the array. It 
	//returns "1" if it is and returns "0" if it isn't.
		InterpreterArrayDataType rightArray = null;
		
		if (GlobalVarMap.containsValue(right)) {
			for (InterpreterDataType IDT: GlobalVarMap.values()) {
				if (IDT.toString().equals(right.toString())) {
					rightArray = (InterpreterArrayDataType) GlobalVarMap.get(right.toString());
					
					for(InterpreterDataType arrayValues: rightArray.getMap().values()) {
						if (arrayValues.toString().equals(left.toString())) {
							return "1";
						}
					}
					
					return "0";
				}
			}
		}
		else {
			for (InterpreterDataType IDT: localVariables.values()) {
				if (IDT.toString().equals(right.toString())) {
					
					rightArray = (InterpreterArrayDataType) localVariables.get(right.toString());
					
					for(InterpreterDataType arrayValues: rightArray.getMap().values()) {
						if (arrayValues.toString().equals(left.toString())) {
							return "1";
						}
					}
					
					return "0";
				}
			}
		}
		return "";
	}
	
	public ReturnType ProcessStatement(HashMap<String, InterpreterDataType> locals, StatementNode statement) {
	//This method processes different statements and returns a ReturnType
		ReturnType ILSreturn = null;
		InterpreterDataType condition = null;
		
		switch (statement.getClass().getName()) {
		//Gets the class name and checks which of the cases has the same name
		
		case "BreakNode":
		//If the name of the class is BreakNode, it returns a new ReturnType
			return new ReturnType(returnEnum.BREAK);
			
		case "ContinueNode":
		//If the name of the class is ContinueNode, it returns a new ReturnType
			return new ReturnType(returnEnum.CONTINUE);
			
		case "DeleteNode":
		//If the name of the class is DeleteNode, the parameter is checked to see if it is a VariableReferenceNode. 
		//If it is, then the parameter is an array. Then the local Hashmap is checked to see if it contains the 
		//array as a key. If it does, then the hashmap is gone through and when the array is found. It checks if the 
		//array has an index, if it does is searches the array and finds the index and deletes it. If it doesn't then 
		//the entire array is deleted. If the local Hashmap does not contain the array, the GlobalVarMap is searched 
		//and the same process is followed.
			
			var Dnode = (DeleteNode) statement;
			VariableReferenceNode VRNnode = null;
			
			if (Dnode.getParameter().getClass().getName().equals("VariableReferenceNode")) {
					VRNnode = (VariableReferenceNode) Dnode.getParameter();
			}
			
			if (locals.containsKey(VRNnode.getValue())) {
				
				for (String string:locals.keySet()) {
					
					if (string.equals(VRNnode.getValue())) {
						var IADT = (InterpreterArrayDataType) locals.get(string);
						
						if (VRNnode.getIndex().isEmpty()) {
							locals.remove(string);
							break;
						}
						
						else {
							var index = (VariableReferenceNode) VRNnode.getIndex().get();
							IADT.getMap().remove(index.getValue());
							break;
						}
					}
				}
			}
			
			else if (GlobalVarMap.containsKey(VRNnode.getValue())) {
				
				for (String string:GlobalVarMap.keySet()) {
					
					if (string.equals(VRNnode.getValue())) {
						var IADT = (InterpreterArrayDataType) locals.get(string);
						
						if (VRNnode.getIndex().isEmpty()) {
							GlobalVarMap.remove(string);
							break;
						}
						else {
							var index = (VariableReferenceNode) VRNnode.getIndex().get();
							IADT.getMap().remove(index.getValue());
							break;
						}
					}
				}
			}
			
			else {
			//If the parameter is not in the local or the GlobalVarMap hashmap then an error is thrown.
				throw new RuntimeException("Hashmaps does not contain the parameter");
			}
			
			return new ReturnType(returnEnum.NONE);
			
		case "DoWhileNode":
		//If the name of the class is DoWhileNode, it calls getIDT on the condition of the dowhile loop and 
		//runs a dowhile loop with the evaluated condition. It calls InterpretListOfStatements(), and returns 
		//the returned value from the method.
			
			var DWnode = (DoWhileNode) statement;
			condition = getIDT(DWnode.getCondition(), locals);
			
			do {
				ILSreturn = InterpretListOfStatements(DWnode.getStatements().getStatements(), locals);
				if (ILSreturn.getCondition().equals(returnEnum.BREAK)) {
					break;
				}
				
			} while ( Boolean.valueOf(condition.getValue()));
					
					
			return ILSreturn;
			
		case "ForNode":
		//If the name of the class is ForNode, ProcessStatement() is called on the initial of the for loop. 
		//Then getIDT is called on the condition of the loop. The evaluated condition is then used as the 
		//condition of the while loop and the InterpretListOfStatements() is called. Then the value that's 
		//returned by the method is used as the returning value.
			
			var Fnode = (ForNode) statement;
			var initial = getIDT(Fnode.getInitial(), locals);
			condition = getIDT(Fnode.getCondition(), locals);
			
			while (Boolean.valueOf(condition.toString())) {
				ILSreturn = InterpretListOfStatements(Fnode.getStatements().getStatements(), locals);
				if (ILSreturn.getCondition().equals(returnEnum.BREAK)) {
					break;
				}
				getIDT(Fnode.getIncrement(), locals);
			}
			
			return ILSreturn;
			
		case "ForEachNode":
		//If the name of the class is ForEachNode, the locals Hashmap is checked to see if it contains the 
		//name of the array. If it does, the hashmap is checked and once the array is found, the array is 
		//entered and then InterpretListOfStatements() is called. The value returned by the method is used 
		//as the returned value. If the local Hashmap doesn't include the array, then the global Hashmap is 
		//searched and follows the same steps. 
			
			var FEnode = (ForEachNode) statement;
			var node =(OperationNode) FEnode.getCondition();
			var arrayVariable = (VariableReferenceNode) node.getLeft();
			var array = (VariableReferenceNode) node.getRight().get();
			
			if (locals.containsKey(array.getValue())) {
				
				for (String string: locals.keySet()) {
					
					if (string.equals(array.getValue())) {
						
						var IADT = (InterpreterArrayDataType) locals.get(string);
						
						for (String variables: IADT.getMap().keySet()) {
							
							IADT.getMap().replace(arrayVariable.getValue(), IADT.getMap().get(variables));
							
							ILSreturn = InterpretListOfStatements(FEnode.getStatements().getStatements(), locals);
							if (ILSreturn.getCondition().equals(returnEnum.BREAK)) {
								break;
							}
						}
					}
				}
			}
			
			else if (GlobalVarMap.containsKey(array.getValue())){
				
				for (String string: GlobalVarMap.keySet()) {
					
					if (string.equals(array.getValue())) {
						
						var IADT = (InterpreterArrayDataType) GlobalVarMap.get(string);
						
						for (String variables: IADT.getMap().keySet()) {
							
							IADT.getMap().replace(arrayVariable.getValue(), IADT.getMap().get(variables));
							
							ILSreturn = InterpretListOfStatements(FEnode.getStatements().getStatements(), GlobalVarMap);
							if (ILSreturn.getCondition().equals(returnEnum.BREAK)) {
								break;
							}
						}
					}
				}
			}
			
			else {
				//If the array is not in the local or the GlobalVarMap hashmap then an error is thrown.
					throw new RuntimeException("Hashmaps does not contain the parameter");
				}
			
			return ILSreturn;
			
		case "IfNode":
		//If the name of the class is IfNode, each conditons within the IfNode is checked and if the 
		//condition is empty or the conition is evaluated by getIDT as true, then InterpretListOfStatements() 
		//is called and returns the value returned by the method.
			
			var Inode = (IfNode) statement;
			int count = 0;
			for (Node Ifnodes: Inode.getConditions()) {
				
				if (Ifnodes == null || getIDT(Ifnodes,locals).getValue().equals("true")) {
					ILSreturn = InterpretListOfStatements(Inode.getStatements().get(count).getStatements(), locals);
					
					if (!ILSreturn.getCondition().equals(returnEnum.NONE)) {
						break;
					}
				}
				count++;
			}
			 
			return ILSreturn;
			
		case "ReturnNode":
		//If the name of the class is ReturnNode, it calls getIDT to get the value that's being returned and 
		//then makes a new ReturnType and returns it
			var Rnode = (ReturnNode) statement;
			var returnValue = getIDT(Rnode, locals);
			return new ReturnType(returnEnum.RETURN, returnValue.toString());
			
		case "WhileNode":
		//If the name of the class is WhileNode, it calls getIDT on the condition of the while loop and 
		//runs a while loop with the evaluated condition. It calls InterpretListOfStatements(), and returns 
		//the returned value from the method.
			
			var Wnode = (WhileNode) statement;
			condition = getIDT(Wnode.getCondition(), locals);
			
			while (Boolean.valueOf(condition.getValue())) {
				ILSreturn = InterpretListOfStatements(Wnode.getStatements().getStatements(), locals);
				
				if (ILSreturn.getCondition().equals(returnEnum.BREAK)) {
				//If the ReturnType has a returnType.BREAK, then it breaks the loop and returns the same ReturnType	
				
					break;
				}
			}
			
			return ILSreturn;
			
		default:
		//If the name of the class is none of the above, getIDT is called and returns a new ReturnType.
			getIDT(statement, locals);
			return new ReturnType(returnEnum.NONE);
		}
	}
	
	public ReturnType InterpretListOfStatements(LinkedList<StatementNode> statements, HashMap<String, InterpreterDataType> locals) {
	//This method checks each statment and calls ProcessStatement() on each. The value that's returned by the method 
	//is used as the returning value.
		ReturnType ILSreturn = null;
		
		for (StatementNode Snode: statements) {
			ILSreturn = ProcessStatement(locals, Snode);
			
			if (!ILSreturn.getCondition().equals(returnEnum.NONE)) {
				break;
			}
		}
		
		return ILSreturn;
	}
	
	public void InterpretProgram (ProgramNode pNode) {
		//This method reads each BlockNode list and interprets them
		var BeginList = pNode.getBeginList();
		
		for (BlockNode begins: BeginList) {
			InterpretBlock(begins);
			lineHandler.SplitAndAssign(AllLines);
		}
		
		var BlockList = pNode.getBlockList();
		for (BlockNode blocks: BlockList) {
			InterpretBlock(blocks);
		}
		
		var EndList = pNode.getEndList();
		for (BlockNode ends: EndList) {
			InterpretBlock(ends);
		}
	}
	
	
	
	
	
	
	public void InterpretBlock(BlockNode block) {
	//This method reads each blocks and interprets them
		if (!block.getCondition().isEmpty()) {
			
			if ( Boolean.valueOf( getIDT(block.getCondition().get(), GlobalVarMap).getValue() ) == true  ) {
				
				for (StatementNode statement: block.getStatements()) {
					ProcessStatement(GlobalVarMap, statement);
				}
			}
		}
		
		else {
			
			for (StatementNode statement: block.getStatements()) {
				ProcessStatement(GlobalVarMap, statement);
			}
		}
	}
	
}