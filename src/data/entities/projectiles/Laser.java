package data.entities.projectiles;

import org.joml.*;

import graphics.models.*;

import game.*;
import game.two.*;
import game.three.*;

import static game.Game.*;

public class Laser extends Projectile {
	
	Vector3f size;
	
	public Laser(Vector3f pos, Vector3f rot, Vector3f size) {
		
		super(
			new Entity2D(
				new Vector2f(pos.x, pos.z),
				new Hitbox2D[] {new Hitbox2D(new Vector2f(pos.x, pos.z), new Vector2f(0.0f), rot.y, size.x, size.z)}
			),
			new Entity3D(pos, new Hitbox3D[] {new Hitbox3D(new Vector3f(pos.x, pos.y, pos.z), new Vector3f(0.0f), rot, size.x, size.y, size.z)}),
			decoder().importModel("container/container.rsr"),
			new LaserPath(), 10, true
		);
		
		this.pos = pos;
		this.rot = rot;
		this.size = size;
		
		model.setAnimation(new LaserAnimation(pos, rot, size));
		model.update(0.0);
		
	}
	
	public void setPos(Vector3f pos) {this.pos.set(pos);}
	
	public void setRot(Vector3f rot) {this.rot.set(rot);}
	
	public void setSize(Vector3f size) {this.size.set(size);}
	
	public Vector3f getPos() {return pos;}
	
	public Vector3f getRot() {return rot;}
	
	public Vector3f getSize() {return size;}
	
	@Override
	public void updateLogic(double dt)
	{
		Hitbox2D hitbox2d = entity2d.getHitbox();
		hitbox2d.w = size.x;
		hitbox2d.h = size.z;
		
		Hitbox3D hitbox3d = entity3d.getHitbox();
		hitbox3d.w = size.x;
		hitbox3d.h = size.y;
		hitbox3d.d = size.z;
	}
	
}

class LaserPath extends Path {
	
	public LaserPath() {super();}
	
	@Override
	public void getTime(Vector3f pos, Vector3f rot, double dt)
	{
		
	}
	
}

class LaserAnimation extends Animation {
	
	Vector3f pos, rot, size;
	
	public LaserAnimation(Vector3f pos, Vector3f rot, Vector3f size) {
		super(null, Double.MAX_VALUE);
		this.pos = pos;
		this.rot = rot;
		this.size = size;
	}
	
	@Override
	public Matrix4f getTransform(String name) {
		
		if (name.equals("container"))
			return new Matrix4f().translate(pos.x, pos.y, pos.z).rotate(rot.x, 1.0f, 0.0f, 0.0f).rotate(rot.y, 0.0f, 1.0f, 0.0f).rotate(rot.z, 0.0f, 0.0f, 1.0f).scale(size);
		
		return new Matrix4f();
	}
	
}