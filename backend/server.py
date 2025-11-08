from fastapi import FastAPI, APIRouter, HTTPException, Query
from fastapi.responses import JSONResponse
from dotenv import load_dotenv
from starlette.middleware.cors import CORSMiddleware
from motor.motor_asyncio import AsyncIOMotorClient
import os
import logging
from pathlib import Path
from pydantic import BaseModel, Field, ConfigDict
from typing import List, Dict, Any, Optional
import uuid
from datetime import datetime, timezone
from ofbiz_client import OFBizClient

ROOT_DIR = Path(__file__).parent
load_dotenv(ROOT_DIR / '.env')

# MongoDB connection
mongo_url = os.environ['MONGO_URL']
client = AsyncIOMotorClient(mongo_url)
db = client[os.environ['DB_NAME']]

# OFBiz client initialization
ofbiz_client = OFBizClient(
    base_url=os.environ.get('OFBIZ_URL', 'https://localhost:8443'),
    username=os.environ.get('OFBIZ_USERNAME', 'admin'),
    password=os.environ.get('OFBIZ_PASSWORD', 'ofbiz'),
    ssl_verify=os.environ.get('OFBIZ_SSL_VERIFY', 'false').lower() == 'true'
)

# Create the main app
app = FastAPI(
    title="OFBiz REST API Wrapper",
    description="REST API wrapper for OFBiz services with service discovery and invocation",
    version="1.0.0",
    docs_url="/docs",
    redoc_url="/redoc"
)

# Create a router with the /api prefix
api_router = APIRouter(prefix="/api")

# ================== Models ==================

class StatusCheck(BaseModel):
    model_config = ConfigDict(extra="ignore")
    
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    client_name: str
    timestamp: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

class StatusCheckCreate(BaseModel):
    client_name: str

class ServiceParameter(BaseModel):
    """Model for service parameter"""
    name: str = Field(..., description="Parameter name")
    type: str = Field(..., description="Parameter type (String, Integer, Date, etc.)")
    mode: str = Field(default="IN", description="Parameter mode (IN, OUT, INOUT)")
    optional: bool = Field(default=False, description="Whether parameter is optional")
    description: Optional[str] = Field(None, description="Parameter description")

class OFBizService(BaseModel):
    """Model for OFBiz service metadata"""
    serviceName: str = Field(..., description="Service name")
    description: Optional[str] = Field(None, description="Service description")
    engineName: Optional[str] = Field(None, description="Engine name")
    invoke: Optional[str] = Field(None, description="Invocation method")
    auth: Optional[bool] = Field(True, description="Requires authentication")
    parameters: List[ServiceParameter] = Field(default_factory=list, description="Service parameters")

class ServiceInvocationRequest(BaseModel):
    """Request model for service invocation"""
    parameters: Dict[str, Any] = Field(..., description="Service parameters as key-value pairs")

class ServiceInvocationResponse(BaseModel):
    """Response model for service invocation"""
    success: bool = Field(..., description="Whether invocation was successful")
    status_code: Optional[int] = Field(None, description="HTTP status code")
    data: Optional[Dict[str, Any]] = Field(None, description="Response data")
    error: Optional[str] = Field(None, description="Error message if failed")

class ConnectionStatus(BaseModel):
    """OFBiz connection status"""
    connected: bool = Field(..., description="Whether connection is successful")
    base_url: str = Field(..., description="OFBiz base URL")
    endpoints_tested: Optional[Dict[str, Any]] = Field(None, description="Test results for endpoints")
    error: Optional[str] = Field(None, description="Error message if connection failed")

# ================== Basic Routes ==================

@api_router.get("/", tags=["Health"])
async def root():
    """Health check endpoint"""
    return {"message": "OFBiz REST API Wrapper is running"}

@api_router.post("/status", response_model=StatusCheck, tags=["Health"])
async def create_status_check(input: StatusCheckCreate):
    """Create a status check entry"""
    status_dict = input.model_dump()
    status_obj = StatusCheck(**status_dict)
    
    doc = status_obj.model_dump()
    doc['timestamp'] = doc['timestamp'].isoformat()
    
    _ = await db.status_checks.insert_one(doc)
    return status_obj

@api_router.get("/status", response_model=List[StatusCheck], tags=["Health"])
async def get_status_checks():
    """Get all status check entries"""
    status_checks = await db.status_checks.find({}, {"_id": 0}).to_list(1000)
    
    for check in status_checks:
        if isinstance(check['timestamp'], str):
            check['timestamp'] = datetime.fromisoformat(check['timestamp'])
    
    return status_checks

# ================== OFBiz Routes ==================

@api_router.get("/ofbiz/connection", response_model=ConnectionStatus, tags=["OFBiz"])
async def test_ofbiz_connection():
    """
    Test connection to OFBiz instance
    
    Tests various endpoints to verify connectivity to the OFBiz server.
    """
    try:
        result = ofbiz_client.test_connection()
        return result
    except Exception as e:
        logging.error(f"Connection test failed: {e}")
        raise HTTPException(status_code=500, detail=str(e))

@api_router.get("/ofbiz/services", response_model=List[OFBizService], tags=["OFBiz Services"])
async def get_all_services(
    refresh: bool = Query(False, description="Force refresh from OFBiz"),
    search: Optional[str] = Query(None, description="Search services by name")
):
    """
    Get all available OFBiz services
    
    Returns a list of all discovered OFBiz services with their metadata.
    Can optionally refresh the cache or search for specific services.
    """
    try:
        # Check if we should use cached data
        if not refresh:
            cached_services = await db.ofbiz_services.find({}, {"_id": 0}).to_list(10000)
            if cached_services:
                if search:
                    cached_services = [s for s in cached_services if search.lower() in s['serviceName'].lower()]
                return cached_services
        
        # Discover services from OFBiz
        services = ofbiz_client.discover_services()
        
        # Store in database
        if services:
            # Clear existing cache
            await db.ofbiz_services.delete_many({})
            
            # Insert new services
            for service in services:
                service['last_updated'] = datetime.now(timezone.utc).isoformat()
                await db.ofbiz_services.insert_one(service)
        
        # Apply search filter
        if search:
            services = [s for s in services if search.lower() in s['serviceName'].lower()]
        
        return services
    except Exception as e:
        logging.error(f"Failed to get services: {e}")
        raise HTTPException(status_code=500, detail=str(e))

@api_router.post("/ofbiz/discover", tags=["OFBiz Services"])
async def discover_services():
    """
    Discover and refresh OFBiz services cache
    
    Queries OFBiz to discover all available services and updates the local cache.
    """
    try:
        services = ofbiz_client.discover_services()
        
        # Clear existing cache
        await db.ofbiz_services.delete_many({})
        
        # Store discovered services
        for service in services:
            service['last_updated'] = datetime.now(timezone.utc).isoformat()
            await db.ofbiz_services.insert_one(service)
        
        return {
            "success": True,
            "services_discovered": len(services),
            "services": services
        }
    except Exception as e:
        logging.error(f"Service discovery failed: {e}")
        raise HTTPException(status_code=500, detail=str(e))

@api_router.get("/ofbiz/services/{service_name}", response_model=OFBizService, tags=["OFBiz Services"])
async def get_service_details(service_name: str):
    """
    Get detailed information about a specific OFBiz service
    
    Returns metadata including parameters, description, and invocation details.
    """
    try:
        # Check cache first
        cached_service = await db.ofbiz_services.find_one(
            {"serviceName": service_name},
            {"_id": 0}
        )
        
        if cached_service:
            return cached_service
        
        # Fetch from OFBiz
        service = ofbiz_client.get_service_metadata(service_name)
        
        if not service:
            raise HTTPException(status_code=404, detail=f"Service '{service_name}' not found")
        
        # Cache it
        service['last_updated'] = datetime.now(timezone.utc).isoformat()
        await db.ofbiz_services.insert_one(service)
        
        return service
    except HTTPException:
        raise
    except Exception as e:
        logging.error(f"Failed to get service details: {e}")
        raise HTTPException(status_code=500, detail=str(e))

@api_router.post("/ofbiz/services/{service_name}/invoke", 
                 response_model=ServiceInvocationResponse, 
                 tags=["OFBiz Services"])
async def invoke_service(service_name: str, request: ServiceInvocationRequest):
    """
    Invoke an OFBiz service with parameters
    
    Executes the specified OFBiz service with the provided parameters
    and returns the result.
    """
    try:
        result = ofbiz_client.invoke_service(service_name, request.parameters)
        return result
    except Exception as e:
        logging.error(f"Service invocation failed: {e}")
        raise HTTPException(status_code=500, detail=str(e))

@api_router.get("/ofbiz/services/{service_name}/parameters", 
                response_model=List[ServiceParameter], 
                tags=["OFBiz Services"])
async def get_service_parameters(service_name: str):
    """
    Get parameter information for a specific service
    
    Returns detailed information about all parameters required/supported by the service.
    """
    try:
        service = await db.ofbiz_services.find_one(
            {"serviceName": service_name},
            {"_id": 0, "parameters": 1}
        )
        
        if not service:
            # Try fetching from OFBiz
            service = ofbiz_client.get_service_metadata(service_name)
            if not service:
                raise HTTPException(status_code=404, detail=f"Service '{service_name}' not found")
        
        return service.get('parameters', [])
    except HTTPException:
        raise
    except Exception as e:
        logging.error(f"Failed to get service parameters: {e}")
        raise HTTPException(status_code=500, detail=str(e))

# Include the router in the main app
app.include_router(api_router)

app.add_middleware(
    CORSMiddleware,
    allow_credentials=True,
    allow_origins=os.environ.get('CORS_ORIGINS', '*').split(','),
    allow_methods=["*"],
    allow_headers=["*"],
)

# Configure logging
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s'
)
logger = logging.getLogger(__name__)

@app.on_event("shutdown")
async def shutdown_db_client():
    client.close()
