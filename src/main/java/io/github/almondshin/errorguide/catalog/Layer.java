package io.github.almondshin.errorguide.catalog;

public enum Layer {

	REQUEST("요청"), SECURITY("보안"), NETWORK("네트워크"), ISSUER("카드사"), WEBHOOK("웹훅"), SETTLEMENT("정산");

	private final String label;

	Layer(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

}
