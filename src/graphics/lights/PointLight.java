package graphics.lights;

import org.joml.*;

public class PointLight extends Light
{
	public Vector3f position;
	
	public float constant;
	public float linear;
	public float quadratic;
	
	public PointLight(Vector3f position, LightColor diffuse, LightColor specular, float constant, float linear, float quadratic)
	{
		super(diffuse, specular);
		
		this.position = position;
		this.constant = constant;
		this.linear = linear;
		this.quadratic = quadratic;
	}
}