#version 330 core
struct Material
{
	sampler2D diffuse;
	sampler2D specular;
	sampler2D emission;
	float shininess;
};

struct DirLight
{
	vec3 direction;
	
	vec3 diffuse;
	vec3 specular;
};

struct PointLight
{
	vec3 position;
	
	vec3 diffuse;
	vec3 specular;
	
	float constant;
	float linear;
	float quadratic;
};
#define MAX_POINT_LIGHTS 128

struct SpotLight
{
	vec3 position;
	
	vec3 direction;
	vec3 diffuse;
	vec3 specular;
	
	float cutoff;
	float outerCutoff;
	
	float constant;
	float linear;
	float quadratic;
};
#define MAX_SPOT_LIGHTS 16

out vec4 FragColor;

in vec2 TexCoord;
in vec3 Normal;
in vec3 FragPos;

uniform Material material;

uniform vec3 ambientLight;
uniform DirLight dirLight;
uniform PointLight pointLights[MAX_POINT_LIGHTS];
uniform int numPointLights = 0;
uniform SpotLight spotLights[MAX_SPOT_LIGHTS];
uniform int numSpotLights = 0;
uniform vec3 viewPos;

vec3 CalcDirLight(DirLight light, vec3 normal, vec3 viewDir);
vec3 CalcPointLight(PointLight light, vec3 normal, vec3 fragPos, vec3 viewDir);
vec3 CalcSpotLight(SpotLight light, vec3 normal, vec3 fragPos, vec3 viewDir);

void main()
{
    vec3 norm = normalize(Normal);
    vec3 viewDir = normalize(viewPos - FragPos);
	
    vec3 result = CalcDirLight(dirLight, norm, viewDir);
    
    for(int i = 0; i < numPointLights; i++)
        result += CalcPointLight(pointLights[i], norm, FragPos, viewDir);    
    
	for(int i = 0; i < numSpotLights; i++)
		result += CalcSpotLight(spotLights[i], norm, FragPos, viewDir);    
		
	result += vec3(texture(material.diffuse, TexCoord)) * ambientLight;
    
    FragColor = vec4(result, texture(material.diffuse, TexCoord).w) + vec4(texture(material.emission, TexCoord).xyz * texture(material.emission, TexCoord).w, 1.0);
}

vec3 CalcDirLight(DirLight light, vec3 normal, vec3 viewDir)
{
    vec3 lightDir = normalize(-light.direction);
    // diffuse shading
    float diff = max(dot(normal, lightDir), 0.0);
    // specular shading
    vec3 reflectDir = reflect(-lightDir, normal);
    float spec = pow(max(dot(viewDir, reflectDir), 0.0), max(material.shininess, 1.0));
    // combine results
    vec3 diffuse = light.diffuse * diff * vec3(texture(material.diffuse, TexCoord));
    vec3 specular = light.specular * spec * vec3(texture(material.specular, TexCoord));
    vec3 result = (diffuse + specular);
	
	if(isnan(result.x) || isnan(result.y) || isnan(result.z))
		return vec3(0, 0, 0);
	
    return result;
}

vec3 CalcPointLight(PointLight light, vec3 normal, vec3 fragPos, vec3 viewDir)
{
	if(light.constant < 0.0)
		return vec3(0);
	
    vec3 lightDir = normalize(light.position - fragPos);
    // diffuse shading
    float diff = max(dot(normal, lightDir), 0.0);
    // specular shading
    vec3 reflectDir = normalize(reflect(-lightDir, normal));	
	float numbert = pow(max(dot(viewDir, reflectDir), 0.0), max(material.shininess, 1.0));
	
    // attenuation
    float distance = length(light.position - fragPos);
    float attenuation = 1.0 / (light.constant + light.linear * distance + light.quadratic * (distance * distance));    
    // combine results
    vec3 diffuse = light.diffuse * diff * vec3(texture(material.diffuse, TexCoord));
    vec3 specular = light.specular * numbert * vec3(texture(material.specular, TexCoord));
    diffuse *= attenuation;
    specular *= attenuation;
    vec3 result = (diffuse + specular);
	
	if(isnan(result.x) || isnan(result.y) || isnan(result.z))
		return vec3(0, 0, 0);
	
    return result;
}

vec3 CalcSpotLight(SpotLight light, vec3 normal, vec3 fragPos, vec3 viewDir)
{
	if(light.cutoff < 0.0 || light.outerCutoff < 0.0)
		return vec3(0);
	
    vec3 lightDir = normalize(light.position - fragPos);
    // diffuse shading
    float diff = max(dot(normal, lightDir), 0.0);
    // specular shading
    vec3 reflectDir = reflect(-lightDir, normal);
    float numbert = pow(max(dot(viewDir, reflectDir), 0.0), max(material.shininess, 1.0));;
    // attenuation
    float distance = length(light.position - fragPos);
    float attenuation = 1.0 / (light.constant + light.linear * distance + light.quadratic * (distance * distance));
    // spotlight intensity
    float theta = dot(lightDir, normalize(-light.direction)); 
    float epsilon = light.cutoff - light.outerCutoff;
    float intensity = clamp((theta - light.outerCutoff) / epsilon, 0.0, 1.0);
    // combine results
    vec3 diffuse = light.diffuse * diff * vec3(texture(material.diffuse, TexCoord));
    vec3 specular = light.specular * numbert * vec3(texture(material.specular, TexCoord));
	
    diffuse *= attenuation * intensity;
    specular *= attenuation * intensity;
	
	vec3 result = (diffuse + specular);
	
	if(isnan(result.x) || isnan(result.y) || isnan(result.z))
		return vec3(0, 0, 0);
	
    return result;
}