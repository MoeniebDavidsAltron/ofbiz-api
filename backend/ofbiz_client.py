import requests
import logging
from typing import Dict, List, Any, Optional
import json
from requests.auth import HTTPBasicAuth
import urllib3

# Disable SSL warnings for self-signed certificates
urllib3.disable_warnings(urllib3.exceptions.InsecureRequestWarning)

logger = logging.getLogger(__name__)

class OFBizClient:
    """Client for connecting to OFBiz and managing services"""
    
    def __init__(self, base_url: str, username: str, password: str, ssl_verify: bool = False):
        self.base_url = base_url.rstrip('/')
        self.username = username
        self.password = password
        self.ssl_verify = ssl_verify
        self.session = requests.Session()
        self.session.auth = HTTPBasicAuth(username, password)
        self.session.verify = ssl_verify
        
    def _make_request(self, method: str, endpoint: str, **kwargs) -> requests.Response:
        """Make HTTP request to OFBiz"""
        url = f"{self.base_url}/{endpoint.lstrip('/')}"
        kwargs['verify'] = self.ssl_verify
        
        try:
            response = self.session.request(method, url, **kwargs)
            logger.info(f"{method} {url} - Status: {response.status_code}")
            return response
        except requests.exceptions.RequestException as e:
            logger.error(f"Request failed: {e}")
            raise
    
    def test_connection(self) -> Dict[str, Any]:
        """Test connection to OFBiz"""
        try:
            # Try various endpoints to check connectivity
            endpoints_to_try = [
                '/rest/services',
                '/webtools/control/ServiceList',
                '/control/main',
                '/'
            ]
            
            results = {}
            for endpoint in endpoints_to_try:
                try:
                    response = self._make_request('GET', endpoint, timeout=5)
                    results[endpoint] = {
                        'status': response.status_code,
                        'success': response.status_code < 400
                    }
                except Exception as e:
                    results[endpoint] = {
                        'status': 'error',
                        'error': str(e),
                        'success': False
                    }
            
            return {
                'connected': any(r['success'] for r in results.values()),
                'base_url': self.base_url,
                'endpoints_tested': results
            }
        except Exception as e:
            logger.error(f"Connection test failed: {e}")
            return {
                'connected': False,
                'error': str(e)
            }
    
    def discover_services_rest(self) -> List[Dict[str, Any]]:
        """Discover services using REST API"""
        try:
            response = self._make_request('GET', '/rest/services')
            if response.status_code == 200:
                data = response.json()
                # Parse response based on OFBiz REST API format
                if isinstance(data, dict) and 'services' in data:
                    return data['services']
                elif isinstance(data, list):
                    return data
                else:
                    return [data]
            else:
                logger.warning(f"REST services endpoint returned {response.status_code}")
                return []
        except Exception as e:
            logger.error(f"Failed to discover services via REST: {e}")
            return []
    
    def discover_services_webtools(self) -> List[Dict[str, Any]]:
        """Discover services by parsing webtools interface"""
        try:
            # Try to get service list from webtools
            response = self._make_request('GET', '/webtools/control/ServiceList')
            if response.status_code == 200:
                # This would require HTML parsing - simplified for now
                logger.info("Webtools endpoint accessible")
                return self._parse_webtools_services(response.text)
            return []
        except Exception as e:
            logger.error(f"Failed to access webtools: {e}")
            return []
    
    def _parse_webtools_services(self, html_content: str) -> List[Dict[str, Any]]:
        """Parse service list from HTML content"""
        # Simplified - would need proper HTML parsing with BeautifulSoup
        # For now, return mock data structure
        return []
    
    def get_mock_services(self) -> List[Dict[str, Any]]:
        """Return mock OFBiz services for demonstration"""
        return [
            {
                "serviceName": "createPerson",
                "description": "Create a new person in the system",
                "engineName": "entity-auto",
                "invoke": "create",
                "auth": True,
                "parameters": [
                    {"name": "firstName", "type": "String", "mode": "IN", "optional": False},
                    {"name": "lastName", "type": "String", "mode": "IN", "optional": False},
                    {"name": "birthDate", "type": "Date", "mode": "IN", "optional": True}
                ]
            },
            {
                "serviceName": "updatePerson",
                "description": "Update an existing person",
                "engineName": "entity-auto",
                "invoke": "update",
                "auth": True,
                "parameters": [
                    {"name": "partyId", "type": "String", "mode": "IN", "optional": False},
                    {"name": "firstName", "type": "String", "mode": "IN", "optional": True},
                    {"name": "lastName", "type": "String", "mode": "IN", "optional": True}
                ]
            },
            {
                "serviceName": "deletePerson",
                "description": "Delete a person from the system",
                "engineName": "entity-auto",
                "invoke": "delete",
                "auth": True,
                "parameters": [
                    {"name": "partyId", "type": "String", "mode": "IN", "optional": False}
                ]
            },
            {
                "serviceName": "getPartyInformation",
                "description": "Get detailed information about a party",
                "engineName": "simple",
                "invoke": "read",
                "auth": True,
                "parameters": [
                    {"name": "partyId", "type": "String", "mode": "IN", "optional": False}
                ]
            },
            {
                "serviceName": "createCustomer",
                "description": "Create a new customer record",
                "engineName": "entity-auto",
                "invoke": "create",
                "auth": True,
                "parameters": [
                    {"name": "firstName", "type": "String", "mode": "IN", "optional": False},
                    {"name": "lastName", "type": "String", "mode": "IN", "optional": False},
                    {"name": "emailAddress", "type": "String", "mode": "IN", "optional": False}
                ]
            }
        ]
    
    def discover_services(self) -> List[Dict[str, Any]]:
        """Discover all available OFBiz services"""
        # Try REST first
        services = self.discover_services_rest()
        
        # If REST fails, try webtools
        if not services:
            services = self.discover_services_webtools()
        
        # If both fail, return mock services for demonstration
        if not services:
            logger.warning("Could not discover services from OFBiz, using mock data")
            services = self.get_mock_services()
        
        return services
    
    def get_service_metadata(self, service_name: str) -> Optional[Dict[str, Any]]:
        """Get detailed metadata for a specific service"""
        try:
            # Try REST endpoint
            response = self._make_request('GET', f'/rest/services/{service_name}')
            if response.status_code == 200:
                return response.json()
            
            # Fallback to discovering all and filtering
            services = self.discover_services()
            for service in services:
                if service.get('serviceName') == service_name:
                    return service
            
            return None
        except Exception as e:
            logger.error(f"Failed to get service metadata: {e}")
            return None
    
    def invoke_service(self, service_name: str, parameters: Dict[str, Any]) -> Dict[str, Any]:
        """Invoke an OFBiz service with parameters"""
        try:
            # Try REST endpoint
            endpoint = f'/rest/services/{service_name}'
            response = self._make_request(
                'POST',
                endpoint,
                json=parameters,
                headers={'Content-Type': 'application/json'},
                timeout=30
            )
            
            if response.status_code in [200, 201]:
                return {
                    'success': True,
                    'status_code': response.status_code,
                    'data': response.json() if response.content else {}
                }
            else:
                return {
                    'success': False,
                    'status_code': response.status_code,
                    'error': response.text
                }
        except Exception as e:
            logger.error(f"Failed to invoke service {service_name}: {e}")
            return {
                'success': False,
                'error': str(e)
            }
