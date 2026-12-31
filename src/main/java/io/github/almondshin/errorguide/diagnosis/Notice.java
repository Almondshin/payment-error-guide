package io.github.almondshin.errorguide.diagnosis;

/** Tells the reader why a report was written without AI. */
public enum Notice {

	NONE(""),
	AI_OFF("AI 연결이 설정되지 않아 등록된 가이드와 해결 사례로 작성했습니다."),
	AI_QUOTA("AI 사용 한도를 넘어 등록된 가이드와 해결 사례로 작성했습니다."),
	AI_FAILED("AI 분석에 실패해 등록된 가이드와 해결 사례로 작성했습니다.");

	private final String text;

	Notice(String text) {
		this.text = text;
	}

	public String getText() {
		return text;
	}

}
