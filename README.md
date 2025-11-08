# OFBiz REST API Wrapper

A comprehensive REST API wrapper for Apache OFBiz that enables service discovery, metadata browsing, and service invocation through a modern web interface with Swagger documentation.

## Features

✅ **Service Discovery** - Automatically discover all available OFBiz services  
✅ **Service Metadata** - View detailed information about each service including parameters, types, and descriptions  
✅ **Service Invocation** - Execute OFBiz services via REST API with easy parameter management  
✅ **Swagger Documentation** - Interactive API documentation available at `/docs`  
✅ **Modern UI** - React-based interface for browsing and testing services  
✅ **Connection Testing** - Verify connectivity to OFBiz instance  

## Quick Start

### Access the Application

- **Web Interface**: Your preview URL
- **API Documentation**: `your-preview-url/docs`
- **ReDoc**: `your-preview-url/redoc`

### Default OFBiz Configuration

The system is configured to connect to:
- **URL**: https://localhost:8443
- **Username**: admin
- **Password**: ofbiz

Update these in `/app/backend/.env` if different.

## API Endpoints

### Connection
- `GET /api/ofbiz/connection` - Test OFBiz connection

### Services
- `GET /api/ofbiz/services` - List all services (query: `refresh`, `search`)
- `POST /api/ofbiz/discover` - Refresh service cache
- `GET /api/ofbiz/services/{serviceName}` - Get service details
- `GET /api/ofbiz/services/{serviceName}/parameters` - Get parameters
- `POST /api/ofbiz/services/{serviceName}/invoke` - Invoke service

## Configuration

Edit `/app/backend/.env`:

```env
OFBIZ_URL="https://localhost:8443"
OFBIZ_USERNAME="admin"
OFBIZ_PASSWORD="ofbiz"
OFBIZ_SSL_VERIFY="false"
```

After changes, restart backend:
```bash
sudo supervisorctl restart backend
```

## Technologies

- **Backend**: FastAPI + Python + MongoDB
- **Frontend**: React + Tailwind CSS
- **API Docs**: Swagger/OpenAPI

## Notes

When OFBiz is not reachable, the system provides mock services for demonstration purposes.
