import java.util.LinkedList;

public class ProgramNode extends Node {
	private LinkedList <FunctionDefinitionNode> functionList;
	private LinkedList <BlockNode> beginList;
	private LinkedList <BlockNode> endList;
	private LinkedList <BlockNode> blockList;
	
	public ProgramNode() {
		this.functionList = new LinkedList <FunctionDefinitionNode>();
		this.beginList = new LinkedList <BlockNode>();
		this.endList = new LinkedList <BlockNode>();
		this.blockList = new LinkedList <BlockNode>();
	}
	
	public void addFunctionNode(FunctionDefinitionNode functionNode) {
		functionList.add(functionNode);
	}
	
	public void addStartBlockNode(BlockNode beginNode) {
		beginList.add(beginNode);
	}
	
	public void addEndBlockNode(BlockNode endNode) {
		endList.add(endNode);
	}
	
	public void addBlockNode(BlockNode block) {
		blockList.add(block);
	}
	
	public LinkedList <FunctionDefinitionNode> getFunctionList() {
		return functionList;
	}
	
	public LinkedList <BlockNode> getBeginList() {
		return beginList;
	}
	
	
	public LinkedList <BlockNode> getEndList() {
		return endList;
	}
	
	public LinkedList <BlockNode> getBlockList() {
		return blockList;
	}
	
	
	@Override
	public String toString() {
		return ("BEGIN: " + beginList + "\n" 
				+ "FUNCTION: " + functionList + "\n"
				+ "BLOCK: " + blockList + "\n"
				+ "END: " + endList + "\n");
	}
}
