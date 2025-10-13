package com.enel.mx.core.constants;

public class EnelConstants {

	public static final String 	ENEL_MX_SERVICE_USER = "enelMxUserService";
	public static final String 	SITE_NAME = "enel-mx";

	public static final String REGEX_NAME = "^[a-zA-ZÁÉÍÓÚáéíóúÑñ\\s]+$";
	public static final String REGEX_COMPANY = "^[a-zA-Z0-9\\u00c0-\\u017e0-9\\ \\-]+$";
	public static final String REGEX_PHONE = "^\\d{7,15}$";
	public static final String REGEX_EMAIL = "^([a-zA-Z0-9\\.\\!\\#\\$\\%\\&\\'\\*\\+\\/\\=\\?\\^\\_\\`\\{\\|\\}\\~\\-])+\\@(([a-zA-Z0-9\\-]{2,})+\\.)+([a-zA-Z0-9]{2,})+$";
	public static final String REGEX_CONTRACT_NUMBER = "^[a-zA-Z0-9]{10}$";
	public static final String REGEX_DETECT_URL = "([a-zA-Z0-9]+://)?([a-zA-Z0-9_]+:[a-zA-Z0-9_]+@)?([a-zA-Z0-9.-]+\\\\.[A-Za-z]{2,4})(:[0-9]+)?(/.*)?";
}
