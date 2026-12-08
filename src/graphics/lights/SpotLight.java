package graphics.lights;

import org.joml.*;

public class SpotLight extends Light
{
	public Vector3f position;
	public Vector3f direction;
	
	public float cutoff;
	public float outerCutoff;
	public float constant;
	public float linear;
	public float quadratic;
	
	public SpotLight(Vector3f position, Vector3f direction, LightColor diffuse, LightColor specular, float cutoff, float outerCutoff, float constant, float linear, float quadratic)
	{
		super(diffuse, specular);
		
		this.position = position;
		this.direction = direction;
		this.cutoff = cutoff;
		this.outerCutoff = outerCutoff;
		this.constant = constant;
		this.linear = linear;
		this.quadratic = quadratic;
	}
}