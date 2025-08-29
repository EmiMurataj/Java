package uri.implementation;

import uri.Host;
import uri.Uri;

public class UriImplementation implements Uri {
	private final String scheme;
	private final Host host;
	private final String userInfo;
	private final String path;
	private final String query;

	public UriImplementation(String scheme, String userInfo, Host host, String path, String query) {
		this.scheme = scheme;
		this.userInfo = userInfo;
		this.host = host;
		this.path = path;
		this.query = query;
	}

	@Override
	public String getScheme() {
		return scheme;
	}

	@Override
	public String getQuery() {
		return query;
	}

	@Override
	public String getUserInfo() {
		return userInfo;
	}

	@Override
	public Host getHost() {
		return host;
	}

	@Override
	public String getPath() {
		return path;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append(scheme).append("://");
		if (userInfo != null) {
			sb.append(userInfo).append('@');
		}
		if (host != null) {
			sb.append(host.toString());
		}
		if (path != null) {
			sb.append(path);
		}
		if (query != null) {
			sb.append('?').append(query);
		}
		return sb.toString();
	}
}
