package data_access;

import use_case.RemoteServiceException;

/**
 * Gets the text of a web page. This is the only way the program talks to the
 * internet, which makes it easy to replace in a test.
 */
public interface HttpClient {

    /**
     * Gets the body of a GET request.
     * @param url the address to read
     * @return the body of the answer
     * @throws RemoteServiceException if the request fails
     */
    String get(String url) throws RemoteServiceException;
}
