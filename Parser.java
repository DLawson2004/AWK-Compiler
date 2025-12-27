import java.rmi.server.Operation;
import java.util.LinkedList;
import java.util.Optional;

public class Parser {
	private TokenManager tokenHandler;
	private LinkedList<StatementNode> statementList;
	private boolean assignCheck = false;

	public Parser(LinkedList tokenList) {
		this.tokenHandler = new TokenManager(tokenList);
	}
	
	public boolean AcceptSeperators() {//Returns true if there's a seperator at the front of the list
		while ( tokenHandler.MoreTokens()) {
			if ( tokenHandler.MatchandRemove(TokenType.SEPERATOR).isPresent() ) {
				return true;
			}
			else {
				break;
			}
		}
		return false;
	}
		
	public ProgramNode Parse() throws Exception {
	//This method returns a node if the token list is empty and functions and blocks 
	//are made using the correct format else it returns a Runtime Exception error.
		ProgramNode startNode = new ProgramNode();

		while (tokenHandler.MoreTokens()) {
			if (!ParseFunction(startNode) && !ParseAction(startNode)) {
				throw new RuntimeException ("Cannot Parse Program");
			}
			
			AcceptSeperators();
		}
		return startNode;	
	}
	
	public boolean ParseFunction(ProgramNode startNode) throws Exception{
	//This method returns true if a function node is made otherwise returns false
		FunctionDefinitionNode addFunction = null;
		var parameterList = new LinkedList <Token>();
		Token functionName = null;
		AcceptSeperators();
		
		if (tokenHandler.MatchandRemove(TokenType.FUNCTION).isPresent() ) {
			
			//Retrieves the function name otherwise an error is thrown
			functionName = tokenHandler.MatchandRemove(TokenType.WORD).orElseThrow( 
			() -> new RuntimeException("No word value for the function"));
			
			if (tokenHandler.MatchandRemove(TokenType.OPEN_PARENTHESIS).isPresent()) {
				
				while (!tokenHandler.MatchandRemove(TokenType.CLOSED_PARENTHESIS).isPresent()) {
				//Retrieves and adds the parameters to a linked list while the closed parenthesis is not present
					
					if (tokenHandler.Peek(0).get().getTokenType().equals(TokenType.WORD)) {
						parameterList.add(tokenHandler.MatchandRemove(TokenType.WORD).get());
					}
					else if (tokenHandler.Peek(0).get().getTokenType().equals(TokenType.NUMBER)) {
						parameterList.add(tokenHandler.MatchandRemove(TokenType.NUMBER).get());
					}
					
					if (!tokenHandler.MoreTokens()) {
					//Throws an error if there's no closed parenthesis and the token list is empty
						throw new RuntimeException ("No closed parenthesis");
					}
					
					if (tokenHandler.MatchandRemove(TokenType.COMMA).isPresent()) {
					//If a comma is present, a seperator can be after the comma
						 AcceptSeperators();
					}	
				}
				//If a closed parenthesis is present, a seperator can be after the comma
				AcceptSeperators();	
			}
			
			addFunction = new FunctionDefinitionNode (functionName, parameterList, parseBlock().getStatements());
			startNode.addFunctionNode(addFunction);
			return true;
		}
		
		return false;
	}
		
	public boolean ParseAction(ProgramNode startNode) throws Exception {	
	//This method returns true if any of the block nodes are made otherwise returns false
		BlockNode block;
		AcceptSeperators();
		
				if (tokenHandler.MatchandRemove(TokenType.BEGIN).isPresent() ) {
					block = parseBlock();		
					startNode.addStartBlockNode(block);
					return true;
				}
				
				else if (tokenHandler.MatchandRemove(TokenType.END).isPresent() ) {
					block = parseBlock();
					startNode.addEndBlockNode(block);
					return true;
				}
				
				else if (tokenHandler.Peek(0).get().getTokenType() == TokenType.OPEN_CURLYBRACKET){
				//Returns true if the head of the token list is not begin nor end, as well as if the 
				//head is not an open curly bracket otherwise returns false
					block = parseBlock();
					startNode.addBlockNode(block);
					return true;
				}
				
				else {
					return false;
				}		
	}
	
	public BlockNode parseBlock () throws Exception{
	//This method returns a block node 
		var statementList = new LinkedList<StatementNode>();
		BlockNode block = null;
		
			if (tokenHandler.MatchandRemove(TokenType.OPEN_CURLYBRACKET).isPresent() ) {
				
				while ( !tokenHandler.MatchandRemove(TokenType.CLOSED_CURLYBRACKET).isPresent() ) {
				//While the closed curly bracket is not present it removes the head token in the token list
					
					if (!tokenHandler.MoreTokens()) {
						throw new RuntimeException ("No closed curly bracket");
					}
					
					statementList.add(parseStatement());
				}
			}
			else {
				statementList.add(parseStatement());
			}
			
			block = new BlockNode(statementList);
			return block;
	}
	
	public Optional<Node> parseOperation() throws Exception {
		var result = parseBottomLevel();
		AcceptSeperators();
		
		if (tokenHandler.MatchandRemove(TokenType.INCREMENT).isPresent()) {
		//Returns an Optional of an Operator Node with Post_Ince as the token
			return Optional.of(new OperationNode(result.get(), Operations.POST_INC));
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.DECREMENT).isPresent()) {
		//Returns an Optional of an Operator Node with Post_Dec as the token
			return Optional.of(new OperationNode(result.get(), Operations.POST_DEC)) ;
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.EXPONENT).isPresent()) {
		//Returns an Optional of an Operator Node with Exp as the token
				var parseOp = parseOperation();
				
				if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
					throw new RuntimeException ("No expression to use exponent");
				}
				
				parseOp = rightAssociation(parseOp);
				return Optional.of(new OperationNode(result.get(), Operations.EXP, parseOp) );
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.MULTIPLICATION).isPresent()) {
		//Returns an Optional of an Operator Node with Mult as the token
				var parseOp = parseOperation();
				
				if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
					throw new RuntimeException ("No expression to multiply");
				}
				
				result = leftAssociation(result, parseOp);
				parseOp = cutRight(parseOp);
				
				return Optional.of(new OperationNode(result.get(), Operations.MULT, parseOp) );
				
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.DIVISION).isPresent()) {
		//Returns an Optional of an Operator Node with Div as the token
				var parseOp = parseOperation();
				
				if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
					throw new RuntimeException ("No expression to divide");
				}
				
				result = leftAssociation(result, parseOp);
				parseOp = cutRight(parseOp);
				return Optional.of(new OperationNode(result.get(), Operations.DIV, parseOp) );
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.MODULUS).isPresent()) {
		//Returns an Optional of an Operator Node with Mod as the token
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No expression to modulus");
			}
			
			result = leftAssociation(result, parseOp);
			parseOp = cutRight(parseOp);
			return Optional.of(new OperationNode(result.get(), Operations.MOD, parseOp) );
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.ADDITION).isPresent()) {
		//Returns an Optional of an Operator Node with Add as the token
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No expression to add");
			}
			
			result = leftAssociation(result, parseOp);
			parseOp = cutRight(parseOp);
			return Optional.of(new OperationNode(result.get(), Operations.ADD, parseOp) );
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.SUBTRACTION).isPresent()) {
		//Returns an Optional of an Operator Node with Sub as the token
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No expression to subtract");
			}
			
			result = leftAssociation(result, parseOp);
			parseOp = cutRight(parseOp);
			return Optional.of(new OperationNode(result.get(), Operations.SUB, parseOp) );
		}
		
		else if (!result.equals(Optional.empty())&& result.get().toString().contains("WORD") && tokenHandler.Peek(0).isPresent() && 
				tokenHandler.Peek(0).get().getTokenType().equals(TokenType.WORD))  { 
		//If peek is not Optional.empty() and it has the token type of WORD then it Returns an Optional of an 
		//Operator Node with Post_Ince as the token
			var parseOp = parseOperation();
			
			result = leftAssociation(result, parseOp);
			parseOp = cutRight(parseOp);
			return Optional.of(new OperationNode(result.get(), Operations.CONCAT, parseOp) ); 
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.LESS_THAN).isPresent()) {
		//Returns an Optional of an Operator Node with Less_Than as the token
			
			if (assignCheck == true) {
			//Checks to see if it has been assigned before, if it has, it returns the result and chenges assignCheck to false
				assignCheck = false;
				return result;
			}
			else {
				assignCheck = true;
			}
			
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No expression to assign");
			}
			assignCheck = false;
			return Optional.of(new OperationNode(result.get(), Operations.L_THAN, parseOp) );
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.LESS_EQUAL).isPresent()) {
		//Returns an Optional of an Operator Node with Less_Equal as the token
			
			if (assignCheck == true) {
			//Checks to see if it has been assigned before, if it has, it returns the result and chenges assignCheck to false
				assignCheck = false;
				return result;
			}
			else {
				assignCheck = true;
			}
			
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No expression to assign");
			}
			assignCheck = false;
			return Optional.of(new OperationNode(result.get(), Operations.L_EQUAL, parseOp) );
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.GREATER_THAN).isPresent()) {
		//Returns an Optional of an Operator Node with Greater_Than as the token
			if (assignCheck == true) {
				assignCheck = false;
				return result;
			}
			else {
				assignCheck = true;
			}
			
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No expression to assign");
			}
			assignCheck = false;
			return Optional.of(new OperationNode(result.get(), Operations.G_THAN, parseOp) );
		}
	
		else if (tokenHandler.MatchandRemove(TokenType.GREATER_EQUAL).isPresent()) {
		//Returns an Optional of an Operator Node with Greater_Equal as the token
			if (assignCheck == true) {
				assignCheck = false;
				return result;
			}
			else {
				assignCheck = true;
			}
			
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No expression to assign");
			}
			assignCheck = false;
			return Optional.of(new OperationNode(result.get(), Operations.G_EQUAL, parseOp) );
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.NOT_EQUAL_TO).isPresent()) {
		//Returns an Optional of an Operator Node with Not_Equal as the token
			if (assignCheck == true) {
				assignCheck = false;
				return result;
			}
			else {
				assignCheck = true;
			}
			
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No expression to assign");
			}
			assignCheck = false;
			return Optional.of(new OperationNode(result.get(), Operations.N_EQUAL, parseOp) );
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.EQUAL_TO).isPresent()) {
		//Returns an Optional of an Operator Node with Equal as the token
			if (assignCheck == true) {
				assignCheck = false;
				return result;
			}
			else {
				assignCheck = true;
			}
			
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No expression to assign");
			}
			assignCheck = false;
			return Optional.of(new OperationNode(result.get(), Operations.EQUAL, parseOp) );
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.MATCH).isPresent()) {
		//Returns an Optional of an Operator Node with Match as the token
			if (assignCheck == true) {
				assignCheck = false;
				return result;
			}
			else {
				assignCheck = true;
			}
			
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No expression to assign");
			}
			assignCheck = false;
			return Optional.of(new OperationNode(result.get(), Operations.MATCH, parseOp) );
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.DOES_NOT_MATCH).isPresent()) {
		//Returns an Optional of an Operator Node with N_Match as the token
			if (assignCheck == true) {
				assignCheck = false;
				return result;
			}
			else {
				assignCheck = true;
			}
			
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No expression to assign");
			}
			assignCheck = false;
			return Optional.of(new OperationNode(result.get(), Operations.N_MATCH, parseOp) );
		}
	
		else if (tokenHandler.MatchandRemove(TokenType.IN).isPresent()) {
		//Returns an Optional of an Operator Node with In as the token
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No array with members");
			}
			
			result = leftAssociation(result, parseOp);
			parseOp = cutRight(parseOp);
			return Optional.of(new OperationNode(result.get(), Operations.IN, parseOp) );
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.COMMA).isPresent()) {
		//Returns an Optional of an Constant Node with the substring of the results node and the parseOp node
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No expression in index");
			}
			
			result = leftAssociation(result, parseOp);
			parseOp = cutRight(parseOp);
			return Optional.of(new ConstantNode(result.get().toString().substring(result.get().toString().indexOf(":") + 1 ) 
				   + " " + parseOp.get().toString()) );
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.AND).isPresent()) {
		//Returns an Optional of an Operator Node with And as the token
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No expression to logically assign");
			}
			
			return Optional.of(new OperationNode(result.get(), Operations.AND, parseOp) );
		}
		else if (tokenHandler.MatchandRemove(TokenType.OR).isPresent()) {
		//Returns an Optional of an Operator Node with Or as the token
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No expression to logically assign");
			}
			
			return Optional.of(new OperationNode(result.get(), Operations.OR, parseOp) );
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.QUESTION).isPresent()) {
		//Returns an Optional of an Ternary Node with the result, parseOp and elseOp as expressions
			var parseOp = parseOperation();
			Optional<Node> elseOp = Optional.empty();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("Empty conditional");
			}
			
			if (tokenHandler.MatchandRemove(TokenType.ELSE).isPresent()) {
				elseOp = parseOperation();
				}
			else { //Throws RuntimeException error if there's no else token after the expression 
				throw new RuntimeException ("There's no else token");
			}
			
			if (elseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("Empty else conditional");
			}
			
			return Optional.of(new TernaryNode(result.get(), parseOp.get(), elseOp.get()) );
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.EXP_ASSIGN).isPresent()) {
		//Returns an Optional of an Assignment Node with Exp as the token
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No expression to exponent");
			}
			
			
			parseOp = rightAssociation(parseOp);
			var opNode = new OperationNode(result.get(), Operations.EXP, parseOp);
			return Optional.of(new AssignmentNode(result.get(), opNode) );
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.MOD_ASSIGN).isPresent()) {
		//Returns an Optional of an Assignment Node with Mod as the token
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No expression to modulus");
			}
			
			parseOp = rightAssociation(parseOp);
			var opNode = new OperationNode(result.get(), Operations.MOD, parseOp);
			return Optional.of(new AssignmentNode(result.get(), opNode) );
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.MULT_ASSIGN).isPresent()) {
		//Returns an Optional of an Assignment Node with Mult as the token
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No expression to multiply");
			}
			
			parseOp = rightAssociation(parseOp);
			var opNode = new OperationNode(result.get(), Operations.MULT, parseOp);
			return Optional.of(new AssignmentNode(result.get(), opNode) );
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.DIV_ASSIGN).isPresent()) {
		//Returns an Optional of an Assignment Node with Div as the token
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No expression to divide");
			}
			
			parseOp = rightAssociation(parseOp);
			var opNode = new OperationNode(result.get(), Operations.DIV, parseOp);
			return Optional.of(new AssignmentNode(result.get(), opNode) );
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.ADD_ASSIGN).isPresent()) {
		//Returns an Optional of an Assignment Node with Add as the token
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No expression to add");
			}
			
			parseOp = rightAssociation(parseOp);
			var opNode = new OperationNode(result.get(), Operations.ADD, parseOp);
			return Optional.of(new AssignmentNode(result.get(), opNode) );
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.SUB_ASSIGN).isPresent()) {
		//Returns an Optional of an Assignment Node with Sub as the token
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No expression to subtract");
			}
			
			parseOp = rightAssociation(parseOp);
			var opNode = new OperationNode(result.get(), Operations.SUB, parseOp);
			return Optional.of(new AssignmentNode(result.get(), opNode) );
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.ASSIGNMENT).isPresent()) {
		//Returns an Optional of an Assignment Node with Assign as the token
			var parseOp = parseOperation();
			
			if (parseOp.equals(Optional.empty())) { //Throws RuntimeException error is parseOperation returns Optional.empty()
				throw new RuntimeException ("No expression to assign");
			}
			
			parseOp = rightAssociation(parseOp);
			
			
			
			var opNode = new OperationNode(result.get(), Operations.ASSIGN, parseOp);
			return Optional.of(new AssignmentNode(result.get(), opNode) );
		}
		
		
		else {
			return result;
		}	
	}

	public Optional<Node>parseBottomLevel() throws Exception {
		//This method returns an optional node if the TokenType is any of the ones below
		//else it returns the ParseLValue method
		AcceptSeperators();
		
		if (tokenHandler.MoreTokens() == false) {
		//Checks if the tokenManager is empty, if it is an Optional.empty() is returned
			return Optional.empty();
		}
		
		else if (tokenHandler.Peek(0).get().getTokenType().equals(TokenType.STRINGLITERALS)) {
		//Checks if the StringLiteral tokentype is at the head of the tokenManager and returns a constant node 
			return Optional.of(new ConstantNode(tokenHandler.MatchandRemove(TokenType.STRINGLITERALS).get().getValue()) );
		}
		
		else if (tokenHandler.Peek(0).get().getTokenType().equals(TokenType.NUMBER)) {
		//Checks if the StringLiteral tokentype is at the head of the tokenManager and returns a constant node 
			return Optional.of( new ConstantNode(tokenHandler.MatchandRemove(TokenType.NUMBER).get().getValue()) );
		}
		
		else if (tokenHandler.Peek(0).get().getTokenType().equals(TokenType.PATTERN)) {
		//Checks if the StringLiteral tokentype is at the head of the tokenManager and returns a pattern node 
			return Optional.of( new PatternNode(tokenHandler.MatchandRemove(TokenType.PATTERN).get().getValue()) );
		}
		
		else if (tokenHandler.Peek(0).get().getTokenType().equals(TokenType.OPEN_PARENTHESIS)) {
			
			var OpenPar = tokenHandler.MatchandRemove(TokenType.OPEN_PARENTHESIS).get();
			
			int separatorCount = 0;
			int count = 0;
			
			while (!tokenHandler.Peek(count).get().getTokenType().equals(TokenType.CLOSED_PARENTHESIS)) {
				
				if (tokenHandler.Peek(count).get().getTokenType().equals(TokenType.SEPERATOR)) {
					separatorCount++;
				}
				
				if (!tokenHandler.MoreTokens()) {
					throw new RuntimeException("No closed parenthesis in the token list");
				}
				count++;
			}
			
		//Checks if the head of the tokenManager is an open parenthesis, if it is, 
		//it runs parseOperation method then checks if there is a closed parenthesis. It returns the parseOperation method
			Optional<Node> newOperation = parseOperation();
			
			if (newOperation.isEmpty()) {
			//If the pasreOperation returns Optional.empty() then an exception is thrown
				throw new RuntimeException("Empty expression");
			}
			
			int newCount = 0;
			count = 0;
			while (!tokenHandler.Peek(count).get().getTokenType().equals(TokenType.CLOSED_PARENTHESIS)) {
				if (tokenHandler.Peek(count).get().getTokenType().equals(TokenType.SEPERATOR)) {
					newCount++;
				}
				count++;
			}
				
			if (newCount < separatorCount) {
				tokenHandler.addHead(OpenPar);
				return newOperation;
			}
				
			if (tokenHandler.MatchandRemove(TokenType.CLOSED_PARENTHESIS).isPresent()) {
				return newOperation;
			}
			else {
			//If there is no closed parenthesis, an exception is thrown
				throw new RuntimeException("No closed parenthesis");
			}
		}
		else if (tokenHandler.MatchandRemove(TokenType.NOT).isPresent()) {
		//Checks if the NOT tokentype is at the head of the tokenManager and returns an operantion node 
			return  Optional.of(  new OperationNode(parseOperation().get(), Operations.NOT) );	
		}
		else if (tokenHandler.MatchandRemove(TokenType.SUBTRACTION).isPresent()) {
		//Checks if the Subtraction tokentype is at the head of the tokenManager and returns an operantion node 
			return Optional.of(new OperationNode(parseOperation().get(), Operations.UNARY_NEG) );
		}
		else if (tokenHandler.MatchandRemove(TokenType.ADDITION).isPresent()) {
			//Checks if the Addition tokentype is at the head of the tokenManager and returns an operantion node 
			return Optional.of(new OperationNode(parseOperation().get(), Operations.UNARY_POS) );
		}
		else if (tokenHandler.MatchandRemove(TokenType.INCREMENT).isPresent()) {
		//Checks if the Increment tokentype is at the head of the tokenManager and returns an operantion node 
			return Optional.of(new OperationNode(parseOperation().get(), Operations.PRE_INC) );
		}	
		else if (tokenHandler.MatchandRemove(TokenType.DECREMENT).isPresent()) {
		//Checks if the Decrement tokentype is at the head of the tokenManager and returns an operantion node 
			return Optional.of(new OperationNode(parseOperation().get(), Operations.PRE_DEC) );
		}
		else if (functionCheck()) {
			return Optional.of(parseFunctionCall());
		}
		else {
			return ParseLValue();
		}
	}
	
	public Optional<Node> ParseLValue() throws Exception {
	//This method returns an optional node if the TokenType is any of the ones below
	//else it returns Optional.empty()
		String name = null;
		AcceptSeperators();
		
		if (tokenHandler.Peek(0).get().getTokenType().equals(TokenType.WORD)) {
		//Checks if the head tokentype and saves the value of the token if it is
			name = tokenHandler.Peek(0).get().getValue();
		}
		
		if (tokenHandler.MatchandRemove(TokenType.DOLLAR).isPresent()) {

			var tempNode = parseBottomLevel();
			if (!tempNode.equals(Optional.empty())) {
			//if the tempNode is not empty, it makes a new OperationNode and returns it
				var newNode = new OperationNode(tempNode.get(), Operations.DOLLAR);
				return Optional.of(newNode);
			}
			else {
			//Throws an exception if there is no token after the dollar token
				throw new RuntimeException ("Empty value");
			}
		}
		
		else if (tokenHandler.MatchandRemove(TokenType.WORD).isPresent()) {
			
			if (tokenHandler.MatchandRemove(TokenType.OPEN_BRACKET).isPresent()) {
			//Checks if there is a bracket after the word token, it runs parseOperation() 
			//if there is then checks if there is a close bracket token then makes a variableReferencedNode with and index
				
				Optional<Node> parseOp = parseOperation();
				
				if (parseOp.isEmpty()) {
				//Throws an exception if there's nothign between the brackets
					throw new RuntimeException("Empty index");
				}
				
				if (!tokenHandler.MatchandRemove(TokenType.CLOSED_BRACKET).isPresent()) {
				//Throws an exception if there is the closed bracket is not there
					throw new RuntimeException("No closed bracket");
				}
				
				var newNode = new VariableReferenceNode(name, parseOp);
				return Optional.of(newNode);
			}
			
			else {
			//Makes a new variable referenced node without the index
				var newNode = new VariableReferenceNode(name);
				return Optional.of(newNode);
			}	
		}	
		
		return Optional.empty();
	}
	
	public Optional<Node> leftAssociation(Optional<Node> left, Optional<Node> right) {
		String newString = "";
		int index = 0;
		
		if (right.get().toString().contains("Right:")) {
		//Checks if the right node's string includes the string "Right:", if it does a new node will be made and returned
		//otherwise, the same node is returned
		
			if (left.get().toString().contains("Variable") && right.get().toString()
				.substring(0, right.get().toString().indexOf("Right:")).contains("Variable") ) {
			//If both node strings include the string "Variable" then a new VariableReferenceNode will be made
				
				if (right.get().toString().contains(")")) {
					index = right.get().toString().indexOf(")");
					
					newString = left.get().toString().substring(9) + " " 
							 + right.get().toString().substring(14, index);
				} 
				else {
					newString = left.get().toString().substring(9) + " " 
							 + right.get().toString().substring(14, right.get().toString().indexOf(" "));
				}
				
				var newNode = new VariableReferenceNode(newString);
				left = Optional.of(newNode);
						
			}
			
			else if (left.get().toString().contains("Value") && right.get().toString()
					.substring(0, right.get().toString().indexOf("Right:")).contains("Value")) {
			//If both node strings include the string "Value" then a new ConstantNode will be made
				
				index = right.get().toString().indexOf("Right:");
				
				newString = left.get().toString().substring( left.get().toString().indexOf("Value:") + 6, left.get().toString().length() - 1) 
							  + " " + right.get().toString().substring(11, index);
				
				/*if (right.get().toString().contains(")")) {
					index = right.get().toString().indexOf(")");
				}
				else {
					newString = left.get().toString().substring(left.get().toString().indexOf("Value:") + 6, left.get().toString().length() - 1) 
							+ " " + right.get().toString().substring(5, right.get().toString().indexOf(" "));
				}
				*/
				
				
				var newNode = new ConstantNode(newString);
				left = Optional.of(newNode);
			}
			
			else {
			//A new VariableReferenceNode will be made
				String newLeft = left.get().toString();
				String newRight = "";
			
				if (right.get().toString().contains(")")) { 
				//If the right node's string contains ")" then a new string will be formed from the 
				//substring starting form the index of ")' else a new string will be formed from the 
				//substring of the right node ending at the index of the " " string
					index = right.get().toString().indexOf(")");
					newRight = right.get().toString().substring(0, index);
				}
				else {
					newRight = right.get().toString().substring(0, right.get().toString().indexOf(" "));
				}
				
				newString = newLeft + " " + newRight;	
				var newNode = new VariableReferenceNode(newString, true);
				left = Optional.of(newNode);	
			}
		}	
		
		return left;	
	}
	
	public Optional<Node> cutRight(Optional<Node> right) {
		
		if (right.get().toString().contains("Right:")) {
		//Checks if the right node's string includes the string "Right:", if it does a new node will be made and returned
		//otherwise, the same node is returned
			String newParseString = right.get().toString().substring(right.get().toString().indexOf("ht:") + 3);
			
			if (newParseString.contains("Value")) {
			//Checks to see if the substring of the right node's strign contains the string "Value", if it does
			// a new Constantnode will be made and returned, else a new VariableReferenceNode will be made and returned
				right = Optional.of(new ConstantNode(newParseString.substring( newParseString.indexOf("Value:") + 6)));
			}
			else {
				right = Optional.of(new VariableReferenceNode(newParseString.substring(9)));
			}
		}

		return right;
	}
		
	public Optional<Node> rightAssociation(Optional<Node> right) {
		if (right.get().toString().contains("Right:")) {
		//Checks to see if the right node includes the string "Right:", if it does, it will make a new Node and return it,
		//else it returns the same node
			
			String right1 = right.get().toString().substring(0, right.get().toString().indexOf("Right:"));
			String right2 = right.get().toString().substring(right.get().toString().indexOf("Right:"));
			//Cuts the right node's string into two parts
			
			 
			if (right1.contains("Variable") && right2.contains("Variable")) {
			//If both parts include the string "Variable" then a new VariableReferenceNode will be made
				String newVarString = "";
				
				newVarString = right1.substring(right1.indexOf("ble:") + 4, right1.length() - 1) + " " + right2.substring(right2.indexOf("ble:") + 4);
					
				var newNode = new VariableReferenceNode(newVarString);
				right = Optional.of(newNode);
				
			}
		
			else if (right1.contains("Value") && right2.contains("Value")) {
			//If both parts include the string "Value" then a new ConstantNode will be made
				String newVarString = "";
				
				newVarString = right1.substring(right1.indexOf("lue:" + 3)) + right2.substring(right2.indexOf("lue:") + 3);
					
				var newNode = new ConstantNode(newVarString);
				right = Optional.of(newNode);
			}
			
			else {
				//A new VariableReferenceNode will be made
				String newVarString = "";
				
				String newRight1 = "";
				String newRight2 = "";
					
				if (right1.contains("Variable:")) {
				//Checks if the first part of the right node's string contains the string "Variable:", 
				//if it does, a new string is formed from the substring, removing the "Variable:" string from it
				//else a new string is formed from the substring, removing the "Value:" string from it
					newRight1 = right1.substring(right1.indexOf("ble:" + 3));
				}
				else {
					newRight1 = right1.substring(right1.indexOf("lue:" + 3));
				}
					
				if (right2.contains("Variable:")) {
				//Checks if the second part of the right node's string contains the string "Variable:"
				//if it does, a new string is formed from the substring, removing the "Variable:" string from it
				//else a new string is formed from the substring, removing the "Value:" string from it
					newRight2 = right2.substring(right2.indexOf("ble:") + 3);
				}
				else {
					newRight2 = right2.substring(right2.indexOf("lue:") + 3);
				}
		
				newVarString = newRight1 + "" + newRight2;
				var newNode = new VariableReferenceNode(newVarString, true);
				right = Optional.of(newNode);
			}
		}
		return right;	
	}	
	
	public StatementNode parseStatement() throws Exception {
	//This method makes StatementNodes of different kinds and returns them
		AcceptSeperators();
		var token = tokenHandler.Peek(0).get().getTokenType();
		StatementNode parseStatement = null;
		Node condition;
		BlockNode statements;
		
		switch (token) {
		//Depending on the tokentype, there's a case which it will follow
			case CONTINUE:
			//Makes a new ContinueNode
				tokenHandler.MatchandRemove(token);
				parseStatement = new ContinueNode();
				break;
				
			case BREAK:
			//Makes a new BreakNode
				tokenHandler.MatchandRemove(token);
				parseStatement = new ContinueNode();
				break;
				
			case IF:
			//Makes a new ifNode
				tokenHandler.MatchandRemove(token);
				var newList = new IfNode();
				condition = parseOperation().get();
				AcceptSeperators();
				statements = parseBlock();
				
				
				newList.addConditions(condition);
				newList.addstatements(statements);
				
				while (tokenHandler.MatchandRemove(TokenType.ELSE).isPresent()) {
					
					if (tokenHandler.MatchandRemove(TokenType.IF).isPresent()) {
						condition = parseOperation().get();
						statements = parseBlock();	
						newList.addConditions(condition);
						newList.addstatements(statements);
					}
					else {
						statements = parseBlock();
						newList.addstatements(statements);;
					}		
				}
				parseStatement = newList;
				break;
				
			case FOR:
			//Makes a forNode
				int count = 0;
				boolean inCheck = false;
				
				tokenHandler.MatchandRemove(token);
				
				while (!tokenHandler.Peek(count).get().getTokenType().equals(TokenType.CLOSED_PARENTHESIS)) {
				//Checks to see which for node will be made
					if (tokenHandler.Peek(count).get().getTokenType().equals(TokenType.IN)) {
						inCheck = true;
						break;
					}
					count++;
				}
				
				if (inCheck == true) {
				//If inCheck is true, a ForEachNode will be made else a ForNode will be made
					condition = parseOperation().get(); //Runs the parseOperation method to retrieve the condition for the ForEachNode
					
					AcceptSeperators();
					statements = parseBlock();//Runs the parseBlock method to retrieve the statements within the ForEachNode
					parseStatement = new ForEachNode(condition, statements);
				}
				else {
					var initialize = parseOperation().get();
					condition = parseOperation().get(); //Runs the parseOperation method to retrieve the condition for the ForEachNode
					var increment = parseOperation().get();
					AcceptSeperators();
					statements = parseBlock(); //Runs the parseBlock method to retrieve the statements within the ForEachNode
					parseStatement = new ForNode(initialize,condition,increment, statements);
				}
				break;
				
			case DELETE:
			//Makes a new DeleteNode
				tokenHandler.MatchandRemove(token);
				condition = parseOperation().get(); //Runs the parseOperation method to retrieve the condition for the DeleteNode
				parseStatement = new DeleteNode(condition);
				break;
				
			case WHILE:
			//Makes a new WhileNode
				tokenHandler.MatchandRemove(token);
				condition = parseOperation().get(); //Runs the parseOperation method to retrieve the condition for the WhileNode
				AcceptSeperators();
				statements = parseBlock(); //Runs the parseBlock method to retrieve the statements within the WhileNode
				
				parseStatement = new WhileNode(condition, statements);
				break;
				
			case DO:
			//Makes a new DoWhileNode
				tokenHandler.MatchandRemove(token);
				statements = parseBlock(); //Runs the parseBlock method to retrieve the statements within the DoWhileNode
				
				tokenHandler.MatchandRemove(TokenType.WHILE);
				condition = parseOperation().get(); //Runs the parseOperation method to retrieve the condition for the DoWhileNode
				AcceptSeperators();
				
				parseStatement = new DoWhileNode(condition, statements);
				break;
				
			case RETURN:
			//Makes a new ReturnNode
				tokenHandler.MatchandRemove(token);
				condition = parseOperation().get(); //Runs the parseOperation method to retrieve the condition for the ReturnNode
				parseStatement = new ReturnNode(condition);
				break;
				
			default:
				//Makes a new OtherStatmentNode for statements that doesn't fall within any of the categories above
				parseStatement =  new OtherStatementNode(parseOperation().get());
				//parseStatement = (StatementNode) parseOperation().get();
				break;
		}
		
		AcceptSeperators();
		return parseStatement;
	}
		
	public boolean functionCheck() {
	//This method checks if the following tokens within tokenHandler will make a function call
		int count = 0;
		TokenType token = tokenHandler.Peek(count).get().getTokenType();
		
		switch (token) {
		case WORD:
			count++;
			
			if (!tokenHandler.Peek(count).isPresent() ) {
				return false;
			}
			
			if (tokenHandler.Peek(count).get().getTokenType().equals(TokenType.OPEN_PARENTHESIS)) {
				count++;
				
				if (!tokenHandler.Peek(count).isPresent() ) {
					return false;
				}
				
				while (!tokenHandler.Peek(count).get().getTokenType().equals(TokenType.CLOSED_PARENTHESIS)) {
					count++;
					
					if (tokenHandler.Peek(count).get().equals(Optional.empty())) {
						throw new RuntimeException("Incomplete function: incomplete parameterlist");
					}
				}
				return true;
			}
			break;
			
		case PRINT:
			
			if (checkPrint(count) == true) {
				return true;
			}
			
			break;
			
		case PRINTF:
			if (checkPrint(count) == true) {
				return true;
			}
			break;
			
		case GETLINE:
			count++;
			
			if (tokenHandler.Peek(count).get().getTokenType().equals(TokenType.WORD)) {
				count++;
			}
			return true;
			
		case EXIT:
			count++;
			
			if (tokenHandler.Peek(count).get().getTokenType().equals(TokenType.WORD) ||
				tokenHandler.Peek(count).get().getTokenType().equals(TokenType.NUMBER)) {
				count++;
				return true;
			}
			break;
			
		case NEXT:
			return true;
			
		case NEXTFILE:
			return true;
		}
		
		return false;
	}
		
	public FunctionCallNode parseFunctionCall() throws Exception {
	//Makes the FunctionCallNode and returns it
		FunctionCallNode functNode = null;
		LinkedList<Node> parameterList = new LinkedList<Node>();
		Token functName;
		
		TokenType token = tokenHandler.Peek(0).get().getTokenType();
		
		switch (token) {
		case WORD:
			functName = tokenHandler.MatchandRemove(TokenType.WORD).get();
			
			if (tokenHandler.MatchandRemove(TokenType.OPEN_PARENTHESIS).isPresent()) {
				
				while (!tokenHandler.MatchandRemove(TokenType.CLOSED_PARENTHESIS).isPresent()) {
					parameterList.add(parseOperation().get());	
				}
			}
			
			functNode = new FunctionCallNode(functName, parameterList);
			break;
			
		case PRINT:
			functNode = parsePrint();
			break;
			
		case PRINTF:
			functNode = parsePrint();
			break;
			
		case GETLINE:
			functName = tokenHandler.MatchandRemove(TokenType.GETLINE).get();
			parameterList.add(parseOperation().get());
			functNode = new FunctionCallNode(functName, parameterList);
			break;
			
		case EXIT:
			functName = tokenHandler.MatchandRemove(TokenType.EXIT).get();
			parameterList.add(parseOperation().get());
			functNode = new FunctionCallNode(functName, parameterList);
			break;
			
		case NEXT:
			functName = tokenHandler.MatchandRemove(TokenType.NEXT).get();
			functNode = new FunctionCallNode(functName, parameterList);
			break;
			
		case NEXTFILE:
			functName = tokenHandler.MatchandRemove(TokenType.NEXTFILE).get();
			functNode = new FunctionCallNode(functName, parameterList);
			break;
		}
		
		return functNode;
	}		

	public boolean checkPrint(int count) {
		count++;
		
		if (!tokenHandler.Peek(count).isPresent() ) {
			return false;
		}
		
		if (tokenHandler.Peek(count).get().getTokenType().equals(TokenType.OPEN_PARENTHESIS)) {
			count++;
			
			if (!tokenHandler.Peek(count).isPresent() ) {
				return false;
			}
			
			while (!tokenHandler.Peek(count).get().getTokenType().equals(TokenType.CLOSED_PARENTHESIS)) {
				count++;
				
				if (tokenHandler.Peek(count).get().equals(Optional.empty())) {
					throw new RuntimeException("Incomplete function: incomplete parameterlist");
				}
			}
			return true;
		}
		
		else if (!tokenHandler.Peek(count).get().getTokenType().equals(TokenType.OPEN_PARENTHESIS)) {
			while (tokenHandler.Peek(count).get().getTokenType().equals(TokenType.WORD) || 
				   tokenHandler.Peek(count).get().getTokenType().equals(TokenType.STRINGLITERALS) || 
				   tokenHandler.Peek(count).get().getTokenType().equals(TokenType.COMMA) || 
				   tokenHandler.Peek(count).get().getTokenType().equals(TokenType.DOLLAR) || 
				   tokenHandler.Peek(count).get().getTokenType().equals(TokenType.NUMBER) ) {
				
				count++;
			}
			
			return true;	
		}	
		
		return false;
	}
	
	public FunctionCallNode parsePrint() throws Exception {
		LinkedList<Node> parameterList = new LinkedList<Node>();
		Token functName = null;
		
		if (tokenHandler.Peek(0).get().getTokenType().equals(TokenType.PRINT)) {
			functName = tokenHandler.MatchandRemove(TokenType.PRINT).get();
		}
		else if (tokenHandler.Peek(0).get().getTokenType().equals(TokenType.PRINTF)) {
			functName = tokenHandler.MatchandRemove(TokenType.PRINTF).get();
		}
		
		if (tokenHandler.MatchandRemove(TokenType.OPEN_PARENTHESIS).isPresent()) {
			
			while (!tokenHandler.MatchandRemove(TokenType.CLOSED_PARENTHESIS).isPresent()) {
				parameterList.add(parseOperation().get());
			}
		}
		else if (!tokenHandler.Peek(0).get().getTokenType().equals(TokenType.OPEN_PARENTHESIS)) {
			
			while (tokenHandler.Peek(0).get().getTokenType().equals(TokenType.WORD) || 
			       tokenHandler.Peek(0).get().getTokenType().equals(TokenType.STRINGLITERALS) || 
				   tokenHandler.Peek(0).get().getTokenType().equals(TokenType.COMMA) || 
				   tokenHandler.Peek(0).get().getTokenType().equals(TokenType.DOLLAR) || 
				   tokenHandler.Peek(0).get().getTokenType().equals(TokenType.NUMBER)) {
				parameterList.add(parseOperation().get());
			}
		}
		
		return new FunctionCallNode(functName, parameterList);
	}
}
