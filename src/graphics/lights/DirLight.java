package graphics.lights;

import org.joml.*;

public class DirLight extends Light
{
	public Vector3f direction;
	
	public DirLight(Vector3f direction, LightColor diffuse, LightColor specular)
	{
		super(diffuse, specular);
		
		this.direction = direction;
	}
}