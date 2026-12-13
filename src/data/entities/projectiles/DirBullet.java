package data.entities.projectiles;

import org.joml.*;

import graphics.models.*;

import game.*;
import game.two.*;
import game.three.*;

import java.lang.Math;

import static game.Game.*;
import static game.STGTools.*;

public class DirBullet extends Projectile
{
	public DirBullet(Vector3f pos, Vector3f rot, int w, int h, int d, float velocity, int damage, boolean piercing, Model3D model)
	{
		super(null, null, model, null, damage, piercing);
		
		Vector3f rotAngles = new Vector3f(0.0f);
		rotAngles.y = (float) Math.atan2(rot.z, rot.x);
		rotAngles.x = (float) -Math.asin(rot.y);
		
		entity2d = new Entity2D(new Vector2f(pos.x, pos.z), new Hitbox2D[] {new Hitbox2D(new Vector2f(pos.x, pos.z), new Vector2f(0.0f), rotAngles.y, w, h)});
		//entity3d = new Entity3D(pos, rotAngles, )
	}
	
	@Override
	public void updateLogic(double dt) {}
}

class DirPath extends Path
{
	float velocity; // m/s
	
	public DirPath(float velocity)
	{
		super();
		
		this.velocity = velocity;
	}
	
	@Override
	public void getTime(Vector3f pos, Vector3f rot, double dt)
	{
		pos.add(rot.mul((float) dt * velocity));
		rot.div((float) dt * velocity);
	}
}

class DirAnimation extends Animation
{
	Vector3f pos;
	Vector3f rot;
	String parent;
	
	public DirAnimation(Vector3f pos, Vector3f rot, String parent)
	{
		super(null, Double.MAX_VALUE);
		
		this.pos = pos;
		this.rot = rot;
		this.parent = parent;
	}
	
	@Override
	public Matrix4f getTransform(String name)
	{
		if(name.equals(parent))
		{
			return new Matrix4f().translate(pos).rotate(rot.x, 1.0f, 0.0f, 0.0f).rotate(rot.y, 0.0f, 1.0f, 0.0f).rotate(rot.z, 0.0f, 0.0f, 1.0f);
		}
		
		return new Matrix4f();
	}
}