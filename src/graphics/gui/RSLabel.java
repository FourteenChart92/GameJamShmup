package graphics.gui;

import org.joml.*;

public class RSLabel
{
	public int texture;
	public Matrix4f transform;
	float[] transformArr;
	
	public RSLabel(int texture)
	{
		this.texture = texture;
		this.transform = new Matrix4f();
		this.transformArr = new float[16];
	}
	
	public float[] getTransformArray()
	{
		transform.get(transformArr);
		
		return transformArr;
	}
}