import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { useParams, Link } from 'react-router-dom';

const BACKEND_URL = process.env.REACT_APP_BACKEND_URL;
const API = `${BACKEND_URL}/api`;

const ServiceTester = () => {
  const { serviceName } = useParams();
  const [service, setService] = useState(null);
  const [parameters, setParameters] = useState({});
  const [loading, setLoading] = useState(true);
  const [invoking, setInvoking] = useState(false);
  const [result, setResult] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    fetchServiceDetails();
  }, [serviceName]);

  const fetchServiceDetails = async () => {
    try {
      setLoading(true);
      setError(null);
      const response = await axios.get(`${API}/ofbiz/services/${serviceName}`);
      setService(response.data);
      
      // Initialize parameters with empty values
      const initialParams = {};
      response.data.parameters?.forEach(param => {
        initialParams[param.name] = '';
      });
      setParameters(initialParams);
    } catch (err) {
      console.error('Failed to fetch service details:', err);
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleParameterChange = (paramName, value) => {
    setParameters(prev => ({
      ...prev,
      [paramName]: value
    }));
  };

  const handleInvoke = async () => {
    try {
      setInvoking(true);
      setResult(null);
      setError(null);
      
      // Filter out empty optional parameters
      const filteredParams = {};
      Object.keys(parameters).forEach(key => {
        if (parameters[key] !== '') {
          filteredParams[key] = parameters[key];
        }
      });
      
      const response = await axios.post(
        `${API}/ofbiz/services/${serviceName}/invoke`,
        { parameters: filteredParams }
      );
      
      setResult(response.data);
    } catch (err) {
      console.error('Failed to invoke service:', err);
      setError(err.response?.data?.detail || err.message);
    } finally {
      setInvoking(false);
    }
  };

  const getInputType = (type) => {
    if (type === 'Integer' || type === 'Long' || type === 'BigDecimal') return 'number';
    if (type === 'Date' || type === 'Timestamp') return 'datetime-local';
    if (type === 'Boolean') return 'checkbox';
    return 'text';
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-blue-50 via-white to-purple-50 flex items-center justify-center">
        <div className="animate-spin rounded-full h-16 w-16 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  if (error && !service) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-blue-50 via-white to-purple-50">
        <div className="max-w-4xl mx-auto px-4 py-12">
          <div className="bg-red-50 border border-red-200 rounded-lg p-6">
            <h2 className="text-xl font-semibold text-red-800 mb-2">Error Loading Service</h2>
            <p className="text-red-700">{error}</p>
            <Link to="/services" className="mt-4 inline-block text-blue-600 hover:text-blue-800">
              ← Back to Services
            </Link>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 via-white to-purple-50">
      <nav className="bg-white shadow-lg border-b border-gray-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between h-16">
            <div className="flex items-center">
              <Link to="/" className="flex items-center">
                <svg className="h-8 w-8 text-blue-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 12h14M5 12a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v4a2 2 0 01-2 2M5 12a2 2 0 00-2 2v4a2 2 0 002 2h14a2 2 0 002-2v-4a2 2 0 00-2-2m-2-4h.01M17 16h.01" />
                </svg>
                <span className="ml-3 text-xl font-bold text-gray-900">OFBiz REST API</span>
              </Link>
            </div>
            <div className="flex items-center space-x-4">
              <Link to="/" className="text-gray-700 hover:text-blue-600 px-3 py-2 rounded-md text-sm font-medium" data-testid="nav-home">
                Home
              </Link>
              <Link to="/services" className="text-gray-700 hover:text-blue-600 px-3 py-2 rounded-md text-sm font-medium" data-testid="nav-services">
                Services
              </Link>
            </div>
          </div>
        </div>
      </nav>

      <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="mb-6">
          <Link to={`/services/${serviceName}`} className="text-blue-600 hover:text-blue-800 flex items-center" data-testid="back-link">
            <svg className="h-5 w-5 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 19l-7-7 7-7" />
            </svg>
            Back to Service Details
          </Link>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          {/* Input Panel */}
          <div className="bg-white rounded-xl shadow-lg overflow-hidden">
            <div className="bg-gradient-to-r from-green-600 to-blue-600 px-6 py-4">
              <h2 className="text-2xl font-bold text-white" data-testid="tester-title">Test Service</h2>
              <p className="text-green-100 text-sm" data-testid="service-name-display">{serviceName}</p>
            </div>

            <div className="p-6">
              <p className="text-gray-600 mb-6" data-testid="service-description-display">
                {service?.description || 'No description available'}
              </p>

              {service?.parameters && service.parameters.length > 0 ? (
                <div className="space-y-4" data-testid="parameters-form">
                  <h3 className="text-lg font-semibold text-gray-900 mb-4">Parameters</h3>
                  {service.parameters.map((param) => (
                    <div key={param.name} className="space-y-2">
                      <label className="block" htmlFor={param.name}>
                        <div className="flex items-center justify-between mb-1">
                          <span className="text-sm font-medium text-gray-700" data-testid={`param-label-${param.name}`}>
                            {param.name}
                          </span>
                          <div className="flex space-x-1">
                            {!param.optional && (
                              <span className="px-2 py-0.5 bg-red-100 text-red-800 text-xs font-medium rounded">
                                Required
                              </span>
                            )}
                            <span className="px-2 py-0.5 bg-blue-100 text-blue-800 text-xs font-medium rounded">
                              {param.type}
                            </span>
                          </div>
                        </div>
                      </label>
                      {param.type === 'Boolean' ? (
                        <input
                          type="checkbox"
                          id={param.name}
                          checked={parameters[param.name] === 'true' || parameters[param.name] === true}
                          onChange={(e) => handleParameterChange(param.name, e.target.checked.toString())}
                          className="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded"
                          data-testid={`param-input-${param.name}`}
                        />
                      ) : (
                        <input
                          type={getInputType(param.type)}
                          id={param.name}
                          value={parameters[param.name] || ''}
                          onChange={(e) => handleParameterChange(param.name, e.target.value)}
                          placeholder={`Enter ${param.name}`}
                          required={!param.optional}
                          className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                          data-testid={`param-input-${param.name}`}
                        />
                      )}
                      {param.description && (
                        <p className="text-xs text-gray-500">{param.description}</p>
                      )}
                    </div>
                  ))}
                </div>
              ) : (
                <p className="text-gray-600 mb-4" data-testid="no-parameters-message">
                  This service has no parameters
                </p>
              )}

              <button
                onClick={handleInvoke}
                disabled={invoking}
                className="w-full mt-6 px-6 py-3 bg-green-600 text-white rounded-lg hover:bg-green-700 disabled:bg-gray-400 disabled:cursor-not-allowed font-medium flex items-center justify-center"
                data-testid="invoke-service-btn"
              >
                {invoking ? (
                  <>
                    <div className="animate-spin rounded-full h-5 w-5 border-b-2 border-white mr-2"></div>
                    Invoking...
                  </>
                ) : (
                  <>
                    <svg className="h-5 w-5 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 10V3L4 14h7v7l9-11h-7z" />
                    </svg>
                    Invoke Service
                  </>
                )}
              </button>
            </div>
          </div>

          {/* Result Panel */}
          <div className="bg-white rounded-xl shadow-lg overflow-hidden">
            <div className="bg-gradient-to-r from-purple-600 to-pink-600 px-6 py-4">
              <h2 className="text-2xl font-bold text-white" data-testid="result-title">Result</h2>
            </div>

            <div className="p-6">
              {!result && !error && (
                <div className="text-center py-12" data-testid="no-result-message">
                  <svg className="mx-auto h-12 w-12 text-gray-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                  </svg>
                  <p className="mt-2 text-gray-600">No result yet. Invoke the service to see results.</p>
                </div>
              )}

              {error && (
                <div className="bg-red-50 border border-red-200 rounded-lg p-4" data-testid="error-result">
                  <div className="flex">
                    <svg className="h-5 w-5 text-red-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                    </svg>
                    <div className="ml-3">
                      <h3 className="text-sm font-medium text-red-800">Error</h3>
                      <p className="mt-2 text-sm text-red-700">{error}</p>
                    </div>
                  </div>
                </div>
              )}

              {result && (
                <div data-testid="success-result">
                  <div className={`rounded-lg p-4 mb-4 ${
                    result.success 
                      ? 'bg-green-50 border border-green-200' 
                      : 'bg-red-50 border border-red-200'
                  }`}>
                    <div className="flex items-center">
                      {result.success ? (
                        <svg className="h-5 w-5 text-green-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
                        </svg>
                      ) : (
                        <svg className="h-5 w-5 text-red-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M10 14l2-2m0 0l2-2m-2 2l-2-2m2 2l2 2m7-2a9 9 0 11-18 0 9 9 0 0118 0z" />
                        </svg>
                      )}
                      <span className={`ml-2 font-semibold ${
                        result.success ? 'text-green-800' : 'text-red-800'
                      }`} data-testid="result-status">
                        {result.success ? 'Success' : 'Failed'}
                      </span>
                      {result.status_code && (
                        <span className="ml-auto px-2 py-1 bg-gray-200 text-gray-700 text-xs font-medium rounded" data-testid="result-status-code">
                          {result.status_code}
                        </span>
                      )}
                    </div>
                  </div>

                  <div className="bg-gray-50 rounded-lg p-4 overflow-auto max-h-96">
                    <pre className="text-sm text-gray-800 whitespace-pre-wrap" data-testid="result-data">
                      {JSON.stringify(result.data || result.error || result, null, 2)}
                    </pre>
                  </div>

                  <button
                    onClick={() => {
                      navigator.clipboard.writeText(JSON.stringify(result, null, 2));
                      alert('Result copied to clipboard!');
                    }}
                    className="w-full mt-4 px-4 py-2 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300 font-medium flex items-center justify-center"
                    data-testid="copy-result-btn"
                  >
                    <svg className="h-5 w-5 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z" />
                    </svg>
                    Copy Result
                  </button>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ServiceTester;