package io.github.almondshin.errorguide.diagnosis;

public class AiReportException extends RuntimeException {

	private final Notice notice;

	public AiReportException(Notice notice, String message, Throwable cause) {
		super(message, cause);
		this.notice = notice;
	}

	public Notice getNotice() {
		return notice;
	}

}
