package graphics.models;

import org.joml.*;

public class Node
{
	Mesh mesh;
	Material material;
	Matrix4f localTransform;
	Matrix4f transform;
	Node parent;
	
	public Node(Mesh mesh, Material material, Node parent)
	{
		this.mesh = mesh;
		this.material = material;
		this.localTransform = new Matrix4f();
		this.transform = new Matrix4f();
		this.parent = parent;
	}
	
	public void setTransform(Matrix4f localTransform)
	{
		this.localTransform = localTransform;
	}
	
	public Matrix4f getLocalTransform()
	{
		return localTransform;
	}
	
	public Matrix4f getTransform()
	{	
		transform = new Matrix4f(localTransform);
		
		if (parent == null) return transform;
		
		transform.mul(parent.getTransform());
		
		return transform;
	}
	
	public void getTransform(float[] transformArr)
	{
		getTransform().get(transformArr);
	}
	
	public void setMaterial(Material material)
	{
		this.material = material;
	}
	
	public Material getMaterial()
	{
		return material;
	}
	
	public Mesh getMesh()
	{
		return mesh;
	}
	
	public Node getParent()
	{
		return parent;
	}
}