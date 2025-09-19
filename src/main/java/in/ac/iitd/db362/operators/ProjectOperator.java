package in.ac.iitd.db362.operators;

import in.ac.iitd.db362.storage.Tuple;

import java.util.*;

/**
 * Implementation of a simple project operator that implements the operator interface.
 *
 *
 * TODO: Implement the open(), next(), and close() methods!
 * Do not change the constructor or existing member variables.
 */
public class ProjectOperator extends OperatorBase implements Operator {
    private Operator child;
    private List<String> projectedColumns;
    private boolean distinct;
    private Set<ArrayList<Object>> pushed;


    /**
     * Project operator. If distinct is set to true, it does duplicate elimination
     * @param child
     * @param projectedColumns
     * @param distinct
     */
    public ProjectOperator(Operator child, List<String> projectedColumns, boolean distinct) {
        this.child = child;
        this.projectedColumns = projectedColumns;
        this.distinct = distinct;
    }

    @Override
    public void open() {
        // DO NOT REMOVE LOGGING ---
        logger.trace("Open()");
        // -------------------------

        // TODO: Implement me!
        child.open();
        this.pushed=new HashSet<>();
    }

    @Override
    public Tuple next() {
        // DO NOT REMOVE LOGGING ---
        logger.trace("Next()");
        // ------------------------

        //TODO: Implement me!
        if(!this.distinct)
        {
            Tuple nextTuple=child.next();
            if(nextTuple==null)
            {
                // close();
                return null;
            }
            List<Object> newvalues=new ArrayList<>();
            for(int i=0;i<projectedColumns.size();i++)
            {
                newvalues.add(nextTuple.get(projectedColumns.get(i)));
            }
            Tuple anstuple=new Tuple(newvalues, projectedColumns);
            return anstuple;
        }
        else
        {
            while(true)
            {
                Tuple nextTuple=child.next();
                if(nextTuple==null)
                {
                    // close();
                    return null;
                }
                ArrayList<Object> newvalues=new ArrayList<>();
                for(int i=0;i<projectedColumns.size();i++)
                {
                    newvalues.add(nextTuple.get(projectedColumns.get(i)));
                }
                Tuple anstuple=new Tuple(newvalues, projectedColumns);
                if(!pushed.contains(newvalues))
                {
                    pushed.add(newvalues);
                    return anstuple;
                }
            }
        }

        // remove me after implementation
        // throw new RuntimeException("Method not yet implemented");
    }

    @Override
    public void close() {
        // DO NOT REMOVE LOGGING ---
        logger.trace("Close()");
        // ------------------------

        // TODO: Implement me!
        child.close();
    }

    // do not remvoe these methods!
    public Operator getChild() {
        return child;
    }

    public List<String> getProjectedColumns() {
        return projectedColumns;
    }

    public boolean isDistinct() {
        return distinct;
    }
}
