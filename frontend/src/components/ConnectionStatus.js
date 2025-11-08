import React from 'react';

const ConnectionStatus = ({ status, loading, onRefresh }) => {
  if (loading) {
    return (
      <div className="bg-white rounded-xl shadow-lg p-6 border border-gray-200" data-testid="connection-status-loading">
        <div className="flex items-center justify-center">
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
          <span className="ml-3 text-gray-600">Checking OFBiz connection...</span>
        </div>
      </div>
    );
  }

  if (!status) return null;

  return (
    <div className={`rounded-xl shadow-lg p-6 border ${
      status.connected 
        ? 'bg-green-50 border-green-200' 
        : 'bg-yellow-50 border-yellow-200'
    }`} data-testid="connection-status">
      <div className="flex items-start justify-between">
        <div className="flex items-start">
          <div className={`flex-shrink-0 ${
            status.connected ? 'text-green-500' : 'text-yellow-500'
          }`}>
            {status.connected ? (
              <svg className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor" data-testid="connection-success-icon">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
            ) : (
              <svg className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor" data-testid="connection-warning-icon">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
              </svg>
            )}
          </div>
          <div className="ml-3">
            <h3 className={`text-lg font-medium ${
              status.connected ? 'text-green-800' : 'text-yellow-800'
            }`} data-testid="connection-status-title">
              {status.connected ? 'Connected to OFBiz' : 'OFBiz Connection Not Available'}
            </h3>
            <div className="mt-2 text-sm">
              <p className={status.connected ? 'text-green-700' : 'text-yellow-700'} data-testid="connection-status-url">
                <strong>URL:</strong> {status.base_url}
              </p>
              {!status.connected && (
                <p className="text-yellow-700 mt-2" data-testid="connection-status-fallback">
                  Using mock services for demonstration. Connect to your OFBiz instance to access real services.
                </p>
              )}
            </div>
          </div>
        </div>
        <button
          onClick={onRefresh}
          className="flex-shrink-0 bg-white px-3 py-2 border border-gray-300 rounded-md text-sm font-medium text-gray-700 hover:bg-gray-50"
          data-testid="refresh-connection-btn"
        >
          Refresh
        </button>
      </div>
    </div>
  );
};

export default ConnectionStatus;