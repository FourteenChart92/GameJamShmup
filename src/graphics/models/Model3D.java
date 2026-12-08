package graphics.models;

import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

import org.joml.*;

public class Model3D
{
	String parentName;
	Map<String, Node> nodes;
	Animation animation;
	
	public Model3D(Map<String, Node> nodes, String parentName)
	{
		this.parentName = parentName;
		this.nodes = nodes;
		this.animation = null;
	}
	
	public Map<String, Node> getNodes()
	{
		return nodes;
	}
	
	public Node getNode(String name)
	{
		return nodes.get(name);
	}
	
	public String getParentNode()
	{
		return parentName;
	}
	
	public void setAnimation(Animation animation)
	{
		this.animation = animation;
	}
	
	public void update(double dt)
	{
		if(animation != null)
		{
			nodes.forEach((String t, Node u) -> updateNode(t, u));
			animation.updateTime(dt);
		}
	}
	
	private void updateNode(String name, Node node)
	{
		node.setTransform(animation.getTransform(name));
	}
}