package data.entities.projectiles;

import org.joml.*;

import graphics.models.*;

import game.*;
import game.two.*;
import game.three.*;

import static game.Game.*;

public class TestProjectile extends Projectile
{
	public TestProjectile(Vector3f pos)
	{
		super(new Entity2D(new Vector2f(pos.x, pos.z), new Hitbox2D[] {new Hitbox2D(new Vector2f(pos.x, pos.z), new Vector2f(0.0f), 0.0f, 2.5f, 5.0f)}), new Entity3D(pos, new Hitbox3D[] {new Hitbox3D(pos, new Vector3f(0.0f), new Vector3f(0.0f), 2.5f, 2.5f, 5.0f)}), decoder().importModel("container/container.rsr"), new TestPath(), 10, false);
		
		this.pos = pos;
		model.setAnimation(new TestAnimation(pos));
	}
	
	@Override
	public void updateLogic(double dt){}
}

class TestPath extends Path
{
	public TestPath()
	{
		super();
	}
	
	@Override
	public void getTime(Vector3f pos, Vector3f rot, double dt)
	{
		pos.z += 90.0f * dt + scrollSpeed() * dt;
	}
}

class TestAnimation extends Animation
{
	Vector3f pos;
	
	public TestAnimation(Vector3f pos)
	{
		super(null, Double.MAX_VALUE);
		
		this.pos = pos;
	}
	
	@Override
	public Matrix4f getTransform(String name)
	{
		if(name.equals("container"))
		{
			if (pos.z > scroll() + 20.0f) return new Matrix4f().translate(pos).scale(2.5f, 2.5f, 5.0f).scale((30.0f - (pos.z - (scroll() + 20.0f))) / 30.0f);
				
			return new Matrix4f().translate(pos).scale(2.5f, 2.5f, 5.0f);
		}
		
		return new Matrix4f();
	}
}