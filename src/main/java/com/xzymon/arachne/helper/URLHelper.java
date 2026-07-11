package com.xzymon.arachne.helper;

public class URLHelper {
	private static final String URL_PREFIX = "n/?f=";
	private static final String URL_SUFFIX = "&c=0&p=0";

	public static String coreToURL(String fileName) {
		return URL_PREFIX + fileName + URL_SUFFIX;
	}

	public static String urlToCore(String url) {
		return url.replace(URL_PREFIX, "").replace(URL_SUFFIX, "");
	}
}
