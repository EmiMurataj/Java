package uri.implementation;

import uri.Host;
import uri.Uri;
import uri.UriParser;

public class UriParserImplementation implements UriParser {
	private final String uri;

	public UriParserImplementation(String uri) {
		this.uri = uri;
	}

	@Override
	public Uri parse() {
		if (uri == null || uri.isEmpty())
			return null;
		int length = uri.length(), colonIndex = uri.indexOf(':');
		if (colonIndex <= 0)
			return null;
		String scheme = uri.substring(0, colonIndex);
		if (!isValidScheme(scheme))
			return null;
		int pos = colonIndex + 1;
		if (pos == length)
			return null;
		if (pos + 1 >= length || !uri.startsWith("//", pos))
			return null;
		pos += 2;
		if (pos == length)
			return new UriImplementation(scheme, null, new HostImplementation(""), "/", null);
		int authorityEnd = pos;
		while (authorityEnd < length && uri.charAt(authorityEnd) != '/' && uri.charAt(authorityEnd) != '?')
			authorityEnd++;
		String authority = uri.substring(pos, authorityEnd);
		pos = authorityEnd;
		String userInfo = null, hostStr = "";
		if (!authority.isEmpty()) {
			int atIndex = authority.indexOf('@');
			if (atIndex >= 0) {
				userInfo = authority.substring(0, atIndex);
				hostStr = authority.substring(atIndex + 1);
				if (!isValidUserInfo(userInfo))
					return null;
				if (hostStr.isEmpty())
					return null;
			} else {
				hostStr = authority;
			}
		}
		Host host = parseHost(hostStr);
		if (!hostStr.isEmpty() && host == null)
			return null;
		String path = "/";
		if (pos < length && uri.charAt(pos) == '/') {
			int pathEnd = pos;
			while (pathEnd < length && uri.charAt(pathEnd) != '?')
				pathEnd++;
			path = uri.substring(pos, pathEnd);
			pos = pathEnd;
		}
		if (!isValidPath(path))
			return null;
		String query = null;
		if (pos < length && uri.charAt(pos) == '?') {
			query = uri.substring(pos + 1);
			if (!isValidQuery(query))
				return null;
		}
		return new UriImplementation(scheme, userInfo, host, path, query);
	}

	private static boolean isValidScheme(String scheme) {
		if (scheme.isEmpty() || !isAlpha(scheme.charAt(0)))
			return false;
		for (int i = 1; i < scheme.length(); i++) {
			char c = scheme.charAt(i);
			if (!isAlpha(c) && !isDigit(c))
				return false;
		}
		return true;
	}

	private static boolean isAlpha(char c) {
		return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z');
	}

	private static boolean isDigit(char c) {
		return (c >= '0' && c <= '9');
	}

	private Host parseHost(String hostStr) {
		if (hostStr == null)
			return null;
		if (hostStr.isEmpty()) {
			return new HostImplementation("");
		}
		if (looksLikeIPv4(hostStr)) {
			if (isValidIPv4(hostStr)) {
				try {
					return new IPv4AddressImplementation(hostStr);
				} catch (IllegalArgumentException e) {
					return null;
				}
			} else {
				return null;
			}
		} else {
			if (isValidRegName(hostStr)) {
				return new HostImplementation(hostStr);
			}
			return null;
		}
	}

	private boolean looksLikeIPv4(String hostStr) {
		String[] parts = hostStr.split("\\.");
		return parts.length == 4;
	}

	private boolean isValidIPv4(String hostStr) {
		String[] parts = hostStr.split("\\.");
		if (parts.length != 4)
			return false;

		for (String part : parts) {
			if (part.isEmpty())
				return false;
			if (part.length() > 3)
				return false;
			if (part.length() > 1 && part.startsWith("0") && part.length() == 4)
				return false;
			for (char c : part.toCharArray()) {
				if (!isDigit(c))
					return false;
			}
			try {
				int val = Integer.parseInt(part);
				if (val < 0 || val > 255)
					return false;
			} catch (NumberFormatException e) {
				return false;
			}
		}
		return true;
	}

	private boolean isValidRegName(String regName) {
		if (regName.isEmpty())
			return true;

		for (int i = 0; i < regName.length(); i++) {
			char c = regName.charAt(i);
			if (c == '%') {
				if (i + 2 >= regName.length() || !isHexDigit(regName.charAt(i + 1))
						|| !isHexDigit(regName.charAt(i + 2)))
					return false;
				i += 2;
			} else if (!isAlpha(c) && !isDigit(c) && c != '.') {
				return false;
			}
		}
		if (regName.contains(".."))
			return false;

		return true;
	}

	private boolean isValidUserInfo(String userInfo) {
		if (userInfo == null)
			return true;

		for (int i = 0; i < userInfo.length(); i++) {
			char c = userInfo.charAt(i);
			if (c == '%') {
				if (i + 2 >= userInfo.length() || !isHexDigit(userInfo.charAt(i + 1))
						|| !isHexDigit(userInfo.charAt(i + 2)))
					return false;
				i += 2;
			} else if (!isAlpha(c) && !isDigit(c) && ":.-".indexOf(c) == -1) {
				return false;
			}
		}
		return true;
	}

	private boolean isValidPath(String path) {
		if (path == null || path.isEmpty())
			return false;
		for (int i = 0; i < path.length(); i++) {
			char c = path.charAt(i);
			if (c == '%') {
				if (i + 2 >= path.length() || !isHexDigit(path.charAt(i + 1)) || !isHexDigit(path.charAt(i + 2)))
					return false;
				i += 2;
			} else if (!isAlpha(c) && !isDigit(c) && "/-._~".indexOf(c) == -1)
				return false;
		}
		return true;
	}

	private boolean isValidQuery(String query) {
		if (query == null)
			return true;
		for (int i = 0; i < query.length(); i++) {
			char c = query.charAt(i);
			if (c == '%') {
				if (i + 2 >= query.length() || !isHexDigit(query.charAt(i + 1)) || !isHexDigit(query.charAt(i + 2)))
					return false;
				i += 2;
			} else if (!isAlpha(c) && !isDigit(c) && "=&#-. _~".indexOf(c) == -1)
				return false;
		}
		return true;
	}

	private boolean isHexDigit(char c) {
		return (c >= '0' && c <= '9') || (c >= 'A' && c <= 'F') || (c >= 'a' && c <= 'f');
	}
}