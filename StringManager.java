
public class StringManager {
	private String file ;
	private int index;
	
	public StringManager (String file) {
		this.file = file;
		index = 0;
	}
	
	public char Peek(int i) { //looks “i” characters ahead and returns that character but doesn’t move the index
		return file.charAt(i+index);
	}
	
	public String PeekString(int i) {//returns a string of the next “i” characters but doesn’t move the index
		return file.substring(index,index+i);
	}
	
	public char GetChar() {//returns the next character and moves the index
		index++;
		return file.charAt(index-1);//Returns the character instead of skipping to the next character.
	}
	
	public void Swallow(int i) {//moves the index ahead “i” positions
		index = index+i;
	}
	
	public boolean IsDone() {//returns true if we are at the end of the document
		if (index >= file.length()) {
			return true;
		}
		
		return false;
	}
	
	public String Remainder() {//returns the rest of the document as a string
		return file.substring(index);	
	}
}
