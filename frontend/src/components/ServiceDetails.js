import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { useParams, Link, useNavigate } from 'react-router-dom';

const BACKEND_URL = process.env.REACT_APP_BACKEND_URL;
const API = `${BACKEND_URL}/api`;

const ServiceDetails = () => {
  const { serviceName } = useParams();
  const navigate = useNavigate();
  const [service, setService] = useState(null);
  const [loading, setLoading] = useState(true);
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
    } catch (err) {
      console.error('Failed to fetch service details:', err);
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-blue-50 via-white to-purple-50 flex items-center justify-center">
        <div className="animate-spin rounded-full h-16 w-16 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  if (error || !service) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-blue-50 via-white to-purple-50">
        <div className="max-w-4xl mx-auto px-4 py-12">
          <div className="bg-red-50 border border-red-200 rounded-lg p-6" data-testid="error-container">
            <h2 className="text-xl font-semibold text-red-800 mb-2">Error Loading Service</h2>
            <p className="text-red-700">{error || 'Service not found'}</p>
            <Link to="/services" className="mt-4 inline-block text-blue-600 hover:text-blue-800" data-testid="back-to-services-link">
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

      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="mb-6">
          <Link to="/services" className="text-blue-600 hover:text-blue-800 flex items-center" data-testid="back-link">
            <svg className="h-5 w-5 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 19l-7-7 7-7" />
            </svg>
            Back to Services
          </Link>
        </div>

        <div className="bg-white rounded-xl shadow-lg overflow-hidden">
          <div className="bg-gradient-to-r from-blue-600 to-purple-600 px-8 py-6">
            <h1 className="text-3xl font-bold text-white mb-2" data-testid="service-name">{service.serviceName}</h1>
            <p className="text-blue-100" data-testid="service-description">
              {service.description || 'No description available'}
            </p>
          </div>

          <div className="px-8 py-6">
            <div className="grid grid-cols-2 gap-4 mb-6">
              <div className="bg-gray-50 rounded-lg p-4">
                <div className="text-sm text-gray-600 mb-1">Engine Name</div>
                <div className="text-lg font-semibold text-gray-900" data-testid="service-engine">
                  {service.engineName || 'N/A'}
                </div>
              </div>
              <div className="bg-gray-50 rounded-lg p-4">
                <div className="text-sm text-gray-600 mb-1">Invoke Method</div>
                <div className="text-lg font-semibold text-gray-900" data-testid="service-invoke">
                  {service.invoke || 'N/A'}
                </div>
              </div>
              <div className="bg-gray-50 rounded-lg p-4">
                <div className="text-sm text-gray-600 mb-1">Authentication</div>
                <div className="text-lg font-semibold text-gray-900" data-testid="service-auth">
                  {service.auth ? 'Required' : 'Not Required'}
                </div>
              </div>
              <div className="bg-gray-50 rounded-lg p-4">
                <div className="text-sm text-gray-600 mb-1">Parameters</div>
                <div className="text-lg font-semibold text-gray-900" data-testid="service-params-count">
                  {service.parameters?.length || 0}
                </div>
              </div>
            </div>

            <div className="border-t border-gray-200 pt-6">
              <h2 className="text-xl font-semibold text-gray-900 mb-4" data-testid="parameters-title">Parameters</h2>
              {service.parameters && service.parameters.length > 0 ? (
                <div className="space-y-4" data-testid="parameters-list">
                  {service.parameters.map((param, index) => (
                    <div key={index} className="bg-gray-50 rounded-lg p-4 border border-gray-200" data-testid={`parameter-${param.name}`}>
                      <div className="flex items-start justify-between mb-2">
                        <div className="flex items-center">
                          <h3 className="text-lg font-medium text-gray-900" data-testid={`param-name-${param.name}`}>
                            {param.name}
                          </h3>
                          {!param.optional && (
                            <span className="ml-2 px-2 py-1 bg-red-100 text-red-800 text-xs font-medium rounded" data-testid={`param-required-${param.name}`}>
                              Required
                            </span>
                          )}
                          {param.optional && (
                            <span className="ml-2 px-2 py-1 bg-gray-200 text-gray-700 text-xs font-medium rounded" data-testid={`param-optional-${param.name}`}>
                              Optional
                            </span>
                          )}
                        </div>
                        <div className="flex space-x-2">
                          <span className="px-2 py-1 bg-blue-100 text-blue-800 text-xs font-medium rounded" data-testid={`param-type-${param.name}`}>
                            {param.type}
                          </span>
                          <span className="px-2 py-1 bg-purple-100 text-purple-800 text-xs font-medium rounded" data-testid={`param-mode-${param.name}`}>
                            {param.mode}
                          </span>
                        </div>
                      </div>
                      {param.description && (
                        <p className="text-sm text-gray-600 mt-2" data-testid={`param-description-${param.name}`}>
                          {param.description}
                        </p>
                      )}
                    </div>
                  ))}
                </div>
              ) : (
                <p className="text-gray-600" data-testid="no-parameters-message">No parameters defined for this service</p>
              )}
            </div>

            <div className="mt-8 pt-6 border-t border-gray-200">
              <div className="flex gap-4">
                <button
                  onClick={() => navigate(`/services/${serviceName}/test`)}
                  className="flex-1 px-6 py-3 bg-green-600 text-white rounded-lg hover:bg-green-700 font-medium flex items-center justify-center"
                  data-testid="test-service-btn"
                >
                  <svg className="h-5 w-5 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 10V3L4 14h7v7l9-11h-7z" />
                  </svg>
                  Test This Service
                </button>
                <button
                  onClick={() => {
                    navigator.clipboard.writeText(JSON.stringify(service, null, 2));
                    alert('Service metadata copied to clipboard!');
                  }}
                  className="px-6 py-3 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300 font-medium flex items-center justify-center"
                  data-testid="copy-metadata-btn"
                >
                  <svg className="h-5 w-5 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z" />
                  </svg>
                  Copy Metadata
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ServiceDetails;