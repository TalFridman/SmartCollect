package demo;

public class DemoBoundary {
	private String id;
	private String message;

	public DemoBoundary() {
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	@Override
	public String toString() {
		return "{"
		+ "id:" + id 
		+ ", message:" + message 
		+ "}";
	}

}
